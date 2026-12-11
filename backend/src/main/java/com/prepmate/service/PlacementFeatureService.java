package com.prepmate.service;

import com.prepmate.dto.RequestDtos.EligibilityCheckRequest;
import com.prepmate.model.*;
import com.prepmate.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Provides domain logic for company eligibility matching, adaptive aptitude selection,
 * and weak-area / saved-question aggregation for revision mode.
 */
@Service
public class PlacementFeatureService {

    private static final Pattern CGPA_PATTERN = Pattern.compile("(\\d(?:\\.\\d)?)\\+?\\s*CGPA", Pattern.CASE_INSENSITIVE);
    private static final Pattern PERCENT_PATTERN = Pattern.compile("(6[05]|7[05]|80)%");

    private final CompanyPrepModuleRepository companyRepo;
    private final CompanyQuestionRepository companyQuestionRepo;
    private final AptitudeQuestionRepository aptitudeQuestionRepo;
    private final AptitudeAttemptRepository aptitudeAttemptRepo;
    private final CodingProblemRepository codingProblemRepo;
    private final CodingSubmissionRepository codingSubmissionRepo;
    private final StudentSavedQuestionRepository savedQuestionRepo;
    private final StudentQuestionProgressRepository progressRepo;
    private final StudentTargetCompanyRepository targetCompanyRepo;
    private final UserRepository userRepo;

    public PlacementFeatureService(
            CompanyPrepModuleRepository companyRepo,
            CompanyQuestionRepository companyQuestionRepo,
            AptitudeQuestionRepository aptitudeQuestionRepo,
            AptitudeAttemptRepository aptitudeAttemptRepo,
            CodingProblemRepository codingProblemRepo,
            CodingSubmissionRepository codingSubmissionRepo,
            StudentSavedQuestionRepository savedQuestionRepo,
            StudentQuestionProgressRepository progressRepo,
            StudentTargetCompanyRepository targetCompanyRepo,
            UserRepository userRepo
    ) {
        this.companyRepo = companyRepo;
        this.companyQuestionRepo = companyQuestionRepo;
        this.aptitudeQuestionRepo = aptitudeQuestionRepo;
        this.aptitudeAttemptRepo = aptitudeAttemptRepo;
        this.codingProblemRepo = codingProblemRepo;
        this.codingSubmissionRepo = codingSubmissionRepo;
        this.savedQuestionRepo = savedQuestionRepo;
        this.progressRepo = progressRepo;
        this.targetCompanyRepo = targetCompanyRepo;
        this.userRepo = userRepo;
    }

    /** Evaluate a student's academic profile against all matching company modules in MySQL. */
    public Map<String, Object> checkEligibility(Long userId, EligibilityCheckRequest req) {
        userRepo.findById(userId).ifPresent(user -> {
            user.setBranch(req.branch().trim());
            user.setGraduationYear(req.graduationYear());
            userRepo.save(user);
        });

        String catFilter = (req.category() != null && !req.category().isBlank())
                ? req.category().trim().toUpperCase()
                : "ALL";

        List<CompanyPrepModule> companies = "ALL".equals(catFilter)
                ? companyRepo.findAll()
                : companyRepo.findByCategoryOrderByCompanyNameAsc(catFilter);

        List<Map<String, Object>> results = new ArrayList<>();
        int eligibleCount = 0;
        int borderlineCount = 0;
        int notEligibleCount = 0;

        for (CompanyPrepModule comp : companies) {
            Map<String, Object> evaluation = evaluateCompany(comp, req.cgpa(), req.activeBacklogs(),
                    req.branch().trim(), req.graduationYear());
            String status = (String) evaluation.get("status");
            if ("ELIGIBLE".equals(status)) eligibleCount++;
            else if ("BORDERLINE".equals(status)) borderlineCount++;
            else notEligibleCount++;
            results.add(evaluation);
        }

        // Sort ELIGIBLE first, then BORDERLINE, then NOT_ELIGIBLE
        Map<String, Integer> order = Map.of("ELIGIBLE", 0, "BORDERLINE", 1, "NOT_ELIGIBLE", 2);
        results.sort(Comparator.comparingInt(r -> order.getOrDefault(r.get("status"), 2)));

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalChecked", results.size());
        summary.put("eligibleCount", eligibleCount);
        summary.put("borderlineCount", borderlineCount);
        summary.put("notEligibleCount", notEligibleCount);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("summary", summary);
        response.put("results", results);
        return response;
    }

    private Map<String, Object> evaluateCompany(
            CompanyPrepModule comp,
            double cgpa,
            int backlogs,
            String branch,
            int gradYear
    ) {
        String rawCriteria = comp.getEligibilityCriteria() != null ? comp.getEligibilityCriteria() : "";
        String lowerCriteria = rawCriteria.toLowerCase();
        String category = comp.getCategory() != null ? comp.getCategory().toUpperCase() : "SERVICE_BASED";

        double minCgpa = extractMinCgpa(lowerCriteria, category);
        int maxBacklogs = extractMaxBacklogs(lowerCriteria, category);
        boolean branchStrict = lowerCriteria.contains("cs/it") || lowerCriteria.contains("circuital")
                || lowerCriteria.contains("computer") || lowerCriteria.contains("software");
        boolean isCircuitalBranch = isCircuitalOrCsBranch(branch);
        boolean branchMatches = lowerCriteria.contains("all branches") || !branchStrict || isCircuitalBranch;

        List<String> met = new ArrayList<>();
        List<String> gaps = new ArrayList<>();

        if (cgpa >= minCgpa) {
            met.add(String.format("CGPA %.2f meets baseline %.1f+", cgpa, minCgpa));
        } else {
            gaps.add(String.format("CGPA %.2f is below estimated %.1f+ threshold", cgpa, minCgpa));
        }

        if (backlogs <= maxBacklogs) {
            met.add(backlogs == 0 ? "0 active backlogs" : backlogs + " backlogs within limit (" + maxBacklogs + ")");
        } else {
            gaps.add(String.format("%d active backlog(s) exceeds allowed limit (%d)", backlogs, maxBacklogs));
        }

        if (branchMatches) {
            met.add("Branch (" + branch + ") aligns with typical fresher roles");
        } else {
            gaps.add("Role criteria prioritize CS/IT/Circuital branches");
        }

        if (gradYear >= 2024 && gradYear <= 2028) {
            met.add("Graduation batch " + gradYear + " fits campus/fresher cycle");
        } else {
            gaps.add("Graduation year " + gradYear + " may fall outside current fresher drive window");
        }

        String status;
        if (gaps.isEmpty()) {
            status = "ELIGIBLE";
        } else if (gaps.size() == 1 && !branchStrict && cgpa >= minCgpa - 0.5 && backlogs <= maxBacklogs) {
            status = "BORDERLINE";
        } else if (gaps.size() == 1 && backlogs == 0 && cgpa >= minCgpa - 0.4) {
            status = "BORDERLINE";
        } else {
            status = "NOT_ELIGIBLE";
        }

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("companyId", comp.getId());
        row.put("companyName", comp.getCompanyName());
        row.put("category", category);
        row.put("difficultyLevel", comp.getDifficultyLevel());
        row.put("fresherRoles", comp.getFresherRoles());
        row.put("eligibilityCriteria", rawCriteria);
        row.put("careersPageUrl", comp.getCareersPageUrl());
        row.put("minCgpa", minCgpa);
        row.put("maxBacklogs", maxBacklogs);
        row.put("status", status);
        row.put("eligible", "ELIGIBLE".equals(status));
        row.put("metReasons", met);
        row.put("gapReasons", gaps);
        return row;
    }

    private double extractMinCgpa(String lowerCriteria, String category) {
        Matcher m = CGPA_PATTERN.matcher(lowerCriteria);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        Matcher p = PERCENT_PATTERN.matcher(lowerCriteria);
        if (p.find()) {
            return Double.parseDouble(p.group(1)) / 10.0;
        }
        return switch (category) {
            case "PRODUCT_BASED" -> 7.0;
            case "STARTUPS" -> 6.0;
            default -> 6.0;
        };
    }

    private int extractMaxBacklogs(String lowerCriteria, String category) {
        if (lowerCriteria.contains("no active backlog") || lowerCriteria.contains("0 backlog")
                || lowerCriteria.contains("zero backlog")) {
            return 0;
        }
        return "PRODUCT_BASED".equals(category) ? 0 : 1;
    }

    private boolean isCircuitalOrCsBranch(String branch) {
        String b = branch.toLowerCase();
        return b.contains("cs") || b.contains("computer") || b.contains("it")
                || b.contains("information") || b.contains("software") || b.contains("ece")
                || b.contains("eee") || b.contains("electrical") || b.contains("electronic")
                || b.contains("ai") || b.contains("data") || b.contains("mca") || b.contains("bca");
    }

    /** Choose initial adaptive aptitude difficulty based on the student's historical accuracy. */
    public String recommendInitialDifficulty(Long userId) {
        List<AptitudeAttempt> recent = aptitudeAttemptRepo.findByUserIdOrderByAttemptedAtDesc(userId);
        if (recent.isEmpty()) return "MEDIUM";
        double avg = recent.stream().limit(5)
                .mapToDouble(a -> a.getScorePercent() != null ? a.getScorePercent() : 50.0)
                .average().orElse(50.0);
        if (avg >= 80.0) return "HARD";
        if (avg < 55.0) return "EASY";
        return "MEDIUM";
    }

    /** Pick an unseen aptitude question matching category & target difficulty with graceful fallback. */
    public AptitudeQuestion pickNextAdaptiveQuestion(String category, String difficulty, Set<Long> askedIds) {
        List<AptitudeQuestion> all = aptitudeQuestionRepo.findAll();
        List<AptitudeQuestion> unseen = all.stream()
                .filter(q -> !askedIds.contains(q.getId()))
                .toList();
        if (unseen.isEmpty()) return null;

        boolean allCat = category == null || category.isBlank() || "ALL".equalsIgnoreCase(category);
        List<AptitudeQuestion> catPool = allCat
                ? unseen
                : unseen.stream().filter(q -> category.equalsIgnoreCase(q.getCategory())).toList();
        if (catPool.isEmpty()) catPool = unseen;

        List<AptitudeQuestion> diffPool = catPool.stream()
                .filter(q -> difficulty.equalsIgnoreCase(q.getDifficulty()))
                .toList();
        List<AptitudeQuestion> finalPool = diffPool.isEmpty() ? catPool : diffPool;
        return finalPool.get(new Random().nextInt(finalPool.size()));
    }

    /** Sanitized view of an AptitudeQuestion (hides correctOption during live test). */
    public Map<String, Object> toPublicAptitudeQuestion(AptitudeQuestion q) {
        if (q == null) return null;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", q.getId());
        m.put("category", q.getCategory());
        m.put("topic", q.getTopic());
        m.put("difficulty", q.getDifficulty());
        m.put("questionText", q.getQuestionText());
        m.put("optionA", q.getOptionA());
        m.put("optionB", q.getOptionB());
        m.put("optionC", q.getOptionC());
        m.put("optionD", q.getOptionD());
        return m;
    }

    /** Build the student's revision deck from saved questions, target-company gaps, and weak topics. */
    public Map<String, Object> buildRevisionOverview(Long userId) {
        Map<Long, CompanyPrepModule> companyMap = companyRepo.findAll().stream()
                .collect(Collectors.toMap(CompanyPrepModule::getId, c -> c, (a, b) -> a));

        Set<Long> practicedIds = progressRepo.findByStudentId(userId).stream()
                .filter(p -> Boolean.TRUE.equals(p.getPracticed()))
                .map(StudentQuestionProgress::getQuestionId)
                .collect(Collectors.toSet());

        List<Map<String, Object>> savedItems = new ArrayList<>();
        Set<Long> savedIdSet = new HashSet<>();
        for (StudentSavedQuestion sq : savedQuestionRepo.findByStudentIdOrderBySavedAtDesc(userId)) {
            companyQuestionRepo.findById(sq.getQuestionId()).ifPresent(q -> {
                savedIdSet.add(q.getId());
                savedItems.add(toRevisionQuestionDto(q, companyMap.get(q.getCompanyId()), true, practicedIds.contains(q.getId())));
            });
        }

        // Add unpracticed questions from the student's target companies for targeted revision
        List<Map<String, Object>> targetUnpracticed = new ArrayList<>();
        for (StudentTargetCompany tc : targetCompanyRepo.findByStudentId(userId)) {
            CompanyPrepModule comp = companyMap.get(tc.getCompanyId());
            for (CompanyQuestion q : companyQuestionRepo.findByCompanyIdOrderByIdDesc(tc.getCompanyId())) {
                if (!practicedIds.contains(q.getId()) && !savedIdSet.contains(q.getId())) {
                    targetUnpracticed.add(toRevisionQuestionDto(q, comp, false, false));
                }
                if (targetUnpracticed.size() >= 12) break;
            }
            if (targetUnpracticed.size() >= 12) break;
        }

        // Weak aptitude categories (< 75% avg) + matching flashcards
        List<AptitudeAttempt> attempts = aptitudeAttemptRepo.findByUserIdOrderByAttemptedAtDesc(userId);
        Map<String, List<Double>> byCat = new LinkedHashMap<>();
        for (AptitudeAttempt a : attempts) {
            byCat.computeIfAbsent(a.getCategory(), k -> new ArrayList<>())
                    .add(a.getScorePercent() != null ? a.getScorePercent() : 0.0);
        }
        List<Map<String, Object>> weakAptitudeTopics = new ArrayList<>();
        List<AptitudeQuestion> allAptQuestions = aptitudeQuestionRepo.findAll();
        for (Map.Entry<String, List<Double>> entry : byCat.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(d -> d).average().orElse(0.0);
            if (avg < 75.0) {
                List<AptitudeQuestion> drills = allAptQuestions.stream()
                        .filter(q -> "ALL".equalsIgnoreCase(entry.getKey()) || entry.getKey().equalsIgnoreCase(q.getCategory()))
                        .limit(4)
                        .toList();
                Map<String, Object> topicRow = new LinkedHashMap<>();
                topicRow.put("category", entry.getKey());
                topicRow.put("averageScore", Math.round(avg));
                topicRow.put("questions", drills);
                weakAptitudeTopics.add(topicRow);
            }
        }

        // Weak coding submissions (score < 75)
        List<CodingSubmission> subs = codingSubmissionRepo.findByUserIdOrderBySubmittedAtDesc(userId);
        Map<Long, CodingProblem> problemMap = codingProblemRepo.findAll().stream()
                .collect(Collectors.toMap(CodingProblem::getId, p -> p, (a, b) -> a));
        List<Map<String, Object>> weakCoding = new ArrayList<>();
        Set<Long> seenProblem = new HashSet<>();
        for (CodingSubmission sub : subs) {
            int score = sub.getScore() != null ? sub.getScore() : 0;
            if (score < 75 && seenProblem.add(sub.getProblemId())) {
                CodingProblem prob = problemMap.get(sub.getProblemId());
                if (prob != null) {
                    Map<String, Object> cRow = new LinkedHashMap<>();
                    cRow.put("problemId", prob.getId());
                    cRow.put("title", prob.getTitle());
                    cRow.put("language", prob.getLanguage());
                    cRow.put("topic", prob.getTopic());
                    cRow.put("lastScore", score);
                    cRow.put("solutionHint", prob.getSolutionHint());
                    cRow.put("aiFeedback", sub.getAiFeedback());
                    weakCoding.add(cRow);
                }
            }
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("savedQuestions", savedItems);
        out.put("targetUnpracticed", targetUnpracticed);
        out.put("weakAptitudeTopics", weakAptitudeTopics);
        out.put("weakCodingTopics", weakCoding);
        out.put("savedCount", savedItems.size());
        out.put("weakTopicsCount", weakAptitudeTopics.size() + weakCoding.size());
        return out;
    }

    private Map<String, Object> toRevisionQuestionDto(
            CompanyQuestion q,
            CompanyPrepModule comp,
            boolean saved,
            boolean practiced
    ) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", q.getId());
        row.put("companyId", q.getCompanyId());
        row.put("companyName", comp != null ? comp.getCompanyName() : "Company");
        row.put("questionType", q.getQuestionType());
        row.put("difficulty", q.getDifficulty());
        row.put("questionText", q.getQuestionText());
        row.put("answerText", q.getAnswerText());
        row.put("explanation", q.getExplanation());
        row.put("javaSolution", q.getJavaSolution());
        row.put("pythonSolution", q.getPythonSolution());
        row.put("sqlSolution", q.getSqlSolution());
        row.put("interviewDate", q.getInterviewDate());
        row.put("sourceType", q.getSourceType());
        row.put("sourceLabel", q.getSourceLabel());
        row.put("saved", saved);
        row.put("practiced", practiced);
        return row;
    }
}

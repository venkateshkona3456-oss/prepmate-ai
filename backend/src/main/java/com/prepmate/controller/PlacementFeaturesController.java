package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.*;
import com.prepmate.model.*;
import com.prepmate.repository.*;
import com.prepmate.service.GamificationService;
import com.prepmate.service.GeminiService;
import com.prepmate.service.PlacementFeatureService;
import com.prepmate.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * REST endpoints for the 6 interactive placement preparation features:
 * Drive Simulator, Eligibility Checker, Project Defense, Adaptive Aptitude, Group Discussion, and Revision Mode.
 */
@RestController
@RequestMapping("/api/features")
public class PlacementFeaturesController {

    private static final Pattern SCORE_PATTERN = Pattern.compile("SCORE\\s*:\\s*(\\d{1,3})", Pattern.CASE_INSENSITIVE);

    private final PlacementFeatureService featureService;
    private final GeminiService geminiService;
    private final GamificationService gamificationService;
    private final ProgressService progressService;
    private final CompanyPrepModuleRepository companyRepo;
    private final CompanyQuestionRepository companyQuestionRepo;
    private final AptitudeQuestionRepository aptitudeQuestionRepo;
    private final AptitudeAttemptRepository aptitudeAttemptRepo;
    private final CodingProblemRepository codingProblemRepo;
    private final PlacementDriveSessionRepository driveRepo;
    private final AdaptiveAptitudeSessionRepository adaptiveRepo;
    private final ProjectDefenseSessionRepository projectRepo;
    private final GroupDiscussionSessionRepository gdRepo;
    private final StudentQuestionProgressRepository progressRepo;

    public PlacementFeaturesController(
            PlacementFeatureService featureService,
            GeminiService geminiService,
            GamificationService gamificationService,
            ProgressService progressService,
            CompanyPrepModuleRepository companyRepo,
            CompanyQuestionRepository companyQuestionRepo,
            AptitudeQuestionRepository aptitudeQuestionRepo,
            AptitudeAttemptRepository aptitudeAttemptRepo,
            CodingProblemRepository codingProblemRepo,
            PlacementDriveSessionRepository driveRepo,
            AdaptiveAptitudeSessionRepository adaptiveRepo,
            ProjectDefenseSessionRepository projectRepo,
            GroupDiscussionSessionRepository gdRepo,
            StudentQuestionProgressRepository progressRepo
    ) {
        this.featureService = featureService;
        this.geminiService = geminiService;
        this.gamificationService = gamificationService;
        this.progressService = progressService;
        this.companyRepo = companyRepo;
        this.companyQuestionRepo = companyQuestionRepo;
        this.aptitudeQuestionRepo = aptitudeQuestionRepo;
        this.aptitudeAttemptRepo = aptitudeAttemptRepo;
        this.codingProblemRepo = codingProblemRepo;
        this.driveRepo = driveRepo;
        this.adaptiveRepo = adaptiveRepo;
        this.projectRepo = projectRepo;
        this.gdRepo = gdRepo;
        this.progressRepo = progressRepo;
    }

    // --- 1. Full Placement Drive Simulator ---

    @GetMapping("/drive/history")
    public List<PlacementDriveSession> driveHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return driveRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/drive/start")
    public Map<String, Object> startDrive(Authentication auth, @Valid @RequestBody DriveStartRequest req) {
        Long userId = (Long) auth.getPrincipal();
        CompanyPrepModule company = resolveCompany(req.companyId(), req.companyName());

        PlacementDriveSession drive = new PlacementDriveSession();
        drive.setUserId(userId);
        drive.setCompanyId(company != null ? company.getId() : null);
        drive.setCompanyName(company != null ? company.getCompanyName()
                : (req.companyName() != null && !req.companyName().isBlank() ? req.companyName().trim().toUpperCase() : "TCS"));
        drive.setRoleTitle(req.roleTitle().trim());
        drive.setCurrentStage("APTITUDE");
        drive.setCodingPrompt(pickCodingPromptForCompany(company));

        PlacementDriveSession saved = driveRepo.save(drive);

        List<AptitudeQuestion> pool = new ArrayList<>(aptitudeQuestionRepo.findAll());
        Collections.shuffle(pool);
        List<Map<String, Object>> questions = pool.stream()
                .limit(5)
                .map(q -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", q.getId());
                    row.put("category", q.getCategory());
                    row.put("topic", q.getTopic());
                    row.put("difficulty", q.getDifficulty());
                    row.put("questionText", q.getQuestionText());
                    row.put("optionA", q.getOptionA());
                    row.put("optionB", q.getOptionB());
                    row.put("optionC", q.getOptionC());
                    row.put("optionD", q.getOptionD());
                    row.put("correctOption", q.getCorrectOption());
                    return row;
                })
                .toList();

        return Map.of("drive", saved, "aptitudeQuestions", questions);
    }

    @PostMapping("/drive/aptitude")
    public PlacementDriveSession submitDriveAptitude(Authentication auth, @Valid @RequestBody DriveAptitudeSubmitRequest req) {
        Long userId = (Long) auth.getPrincipal();
        PlacementDriveSession drive = ownedDrive(req.driveId(), userId);
        int correct = Math.min(req.correctAnswers(), req.totalQuestions());
        int score = (int) Math.round((correct * 100.0) / req.totalQuestions());
        drive.setAptitudeScore(score);
        drive.setCurrentStage("CODING");
        return driveRepo.save(drive);
    }

    @PostMapping("/drive/coding")
    public Map<String, Object> submitDriveCoding(Authentication auth, @Valid @RequestBody DriveCodingSubmitRequest req) {
        Long userId = (Long) auth.getPrincipal();
        PlacementDriveSession drive = ownedDrive(req.driveId(), userId);
        String lang = req.language().trim().toUpperCase();

        String codeReviewPrompt = String.format(
                "You are conducting Round 2 (Coding Round) of the %s Placement Drive for role %s.\n"
                        + "Problem: %s\nLanguage: %s\nCandidate Submission:\n%s\n\n"
                        + "Give concise constructive feedback (correctness, complexity, edge cases) and end with 'SCORE: <0-100>'.",
                drive.getCompanyName(), drive.getRoleTitle(), drive.getCodingPrompt(), lang, req.code()
        );
        String codeFeedback = geminiService.generateText(codeReviewPrompt);
        int codingScore = extractScore(codeFeedback, 75);

        String techOpeningPrompt = String.format(
                "You are the Round 3 Technical Interviewer at %s for a %s fresher candidate who scored %d/100 in Coding. "
                        + "Ask one realistic, concise technical interview question relevant to %s.",
                drive.getCompanyName(), drive.getRoleTitle(), codingScore, drive.getCompanyName()
        );
        String techQuestion = geminiService.generateText(techOpeningPrompt);

        drive.setCodingLanguage(lang);
        drive.setCodingFeedback(codeFeedback);
        drive.setCodingScore(codingScore);
        drive.setTechnicalTranscript("Interviewer: " + techQuestion);
        drive.setCurrentStage("TECHNICAL");
        PlacementDriveSession saved = driveRepo.save(drive);

        return Map.of("drive", saved, "nextQuestion", techQuestion);
    }

    @PostMapping("/drive/technical")
    public Map<String, Object> submitDriveTechnical(Authentication auth, @Valid @RequestBody DriveInterviewSubmitRequest req) {
        Long userId = (Long) auth.getPrincipal();
        PlacementDriveSession drive = ownedDrive(req.driveId(), userId);

        String transcript = (drive.getTechnicalTranscript() != null ? drive.getTechnicalTranscript() : "")
                + "\nCandidate: " + req.answer().trim();

        String evalPrompt = String.format(
                "Evaluate this Round 3 Technical Interview response for %s (%s).\n\n%s\n\n"
                        + "Provide brief technical feedback (2-3 sentences) and end with 'SCORE: <0-100>'.",
                drive.getCompanyName(), drive.getRoleTitle(), transcript
        );
        String techEval = geminiService.generateText(evalPrompt);
        int techScore = extractScore(techEval, 74);

        String hrPrompt = String.format(
                "You are the Round 4 HR Manager at %s interviewing a %s fresher candidate. "
                        + "Ask one classic behavioral/HR closing question tailored to %s.",
                drive.getCompanyName(), drive.getRoleTitle(), drive.getCompanyName()
        );
        String hrQuestion = geminiService.generateText(hrPrompt);

        drive.setTechnicalTranscript(transcript);
        drive.setTechnicalFeedback(techEval);
        drive.setTechnicalScore(techScore);
        drive.setHrTranscript("HR Interviewer: " + hrQuestion);
        drive.setCurrentStage("HR");
        PlacementDriveSession saved = driveRepo.save(drive);

        return Map.of("drive", saved, "nextQuestion", hrQuestion);
    }

    @PostMapping("/drive/hr")
    public PlacementDriveSession submitDriveHr(Authentication auth, @Valid @RequestBody DriveInterviewSubmitRequest req) {
        Long userId = (Long) auth.getPrincipal();
        PlacementDriveSession drive = ownedDrive(req.driveId(), userId);

        String transcript = (drive.getHrTranscript() != null ? drive.getHrTranscript() : "")
                + "\nCandidate: " + req.answer().trim();

        String hrEvalPrompt = String.format(
                "Evaluate this Round 4 HR Interview response for %s (%s).\n\n%s\n\n"
                        + "Assess communication, attitude, and role fit in 3 sentences, then end with 'SCORE: <0-100>'.",
                drive.getCompanyName(), drive.getRoleTitle(), transcript
        );
        String hrEval = geminiService.generateText(hrEvalPrompt);
        int hrScore = extractScore(hrEval, 78);

        int apt = drive.getAptitudeScore() != null ? drive.getAptitudeScore() : 0;
        int code = drive.getCodingScore() != null ? drive.getCodingScore() : 0;
        int tech = drive.getTechnicalScore() != null ? drive.getTechnicalScore() : 0;
        int overall = (int) Math.round(apt * 0.25 + code * 0.30 + tech * 0.25 + hrScore * 0.20);
        String verdict = overall >= 75 ? "OFFER_READY" : overall >= 55 ? "SHORTLISTED" : "NEEDS_PRACTICE";

        drive.setHrTranscript(transcript);
        drive.setHrFeedback(hrEval);
        drive.setHrScore(hrScore);
        drive.setOverallScore(overall);
        drive.setVerdict(verdict);
        drive.setCurrentStage("COMPLETED");
        drive.setCompletedAt(Instant.now());

        PlacementDriveSession completed = driveRepo.save(drive);
        gamificationService.recordDailyActivity(userId, 35);
        progressService.recalculateReadiness(userId);
        return completed;
    }

    // --- 2. Company Eligibility Checker ---

    @PostMapping("/eligibility/check")
    public Map<String, Object> checkEligibility(Authentication auth, @Valid @RequestBody EligibilityCheckRequest req) {
        Long userId = (Long) auth.getPrincipal();
        return featureService.checkEligibility(userId, req);
    }

    // --- 3. Project Explanation Simulator ---

    @GetMapping("/project/history")
    public List<ProjectDefenseSession> projectHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return projectRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/project/start")
    public Map<String, Object> startProjectDefense(Authentication auth, @Valid @RequestBody ProjectDefenseStartRequest req) {
        Long userId = (Long) auth.getPrincipal();
        String role = (req.targetRole() != null && !req.targetRole().isBlank()) ? req.targetRole().trim() : "Software Engineer";

        String prompt = String.format(
                "You are a technical interviewer assessing a fresher's resume project for a %s role.\n"
                        + "Project: %s\nTech Stack: %s\nDescription: %s\n\n"
                        + "Briefly greet the candidate and ask the first deep technical question about their architecture, database design, or technology choice.",
                role, req.projectTitle().trim(), req.techStack().trim(), req.projectDescription().trim()
        );
        String question = geminiService.generateText(prompt);

        ProjectDefenseSession session = new ProjectDefenseSession();
        session.setUserId(userId);
        session.setProjectTitle(req.projectTitle().trim());
        session.setTechStack(req.techStack().trim());
        session.setProjectDescription(req.projectDescription().trim());
        session.setTargetRole(role);
        session.setTranscript("Interviewer: " + question);
        session.setStatus("IN_PROGRESS");
        ProjectDefenseSession saved = projectRepo.save(session);

        return Map.of("sessionId", saved.getId(), "question", question);
    }

    @PostMapping("/project/reply")
    public Map<String, Object> replyProjectDefense(Authentication auth, @Valid @RequestBody ProjectDefenseReplyRequest req) {
        Long userId = (Long) auth.getPrincipal();
        if (!req.finish() && (req.answer() == null || req.answer().isBlank())) {
            throw new IllegalArgumentException("Please enter your project explanation before sending.");
        }
        ProjectDefenseSession session = projectRepo.findById(req.sessionId())
                .filter(s -> s.getUserId().equals(userId))
                .orElseThrow();

        String candidateText = req.answer() != null ? req.answer().trim() : "[Finished Defense]";
        String updatedTranscript = session.getTranscript() + "\nCandidate: " + candidateText;

        if (req.finish()) {
            String evalPrompt = String.format(
                    "Evaluate how well the student defended their project '%s' (%s).\n\nTranscript:\n%s\n\n"
                            + "Give structured feedback on clarity, system design depth, scalability awareness, and end with 'SCORE: <0-100>'.",
                    session.getProjectTitle(), session.getTechStack(), updatedTranscript
            );
            String evaluation = geminiService.generateText(evalPrompt);
            int score = extractScore(evaluation, 76);

            session.setTranscript(updatedTranscript);
            session.setAiEvaluation(evaluation);
            session.setOverallScore(score);
            session.setStatus("COMPLETED");
            projectRepo.save(session);
            gamificationService.recordDailyActivity(userId, 25);
            progressService.recalculateReadiness(userId);
            return Map.of("evaluation", evaluation, "overallScore", score, "status", "COMPLETED");
        } else {
            String followUpPrompt = String.format(
                    "Continue questioning the candidate about their project '%s' (%s). "
                            + "Briefly comment on their previous explanation and ask a sharper follow-up question on edge cases, performance, or API/DB design.\n\n%s",
                    session.getProjectTitle(), session.getTechStack(), updatedTranscript
            );
            String reply = geminiService.generateText(followUpPrompt);
            session.setTranscript(updatedTranscript + "\nInterviewer: " + reply);
            projectRepo.save(session);
            return Map.of("reply", reply, "status", "IN_PROGRESS");
        }
    }

    // --- 4. Adaptive Aptitude Tests ---

    @GetMapping("/adaptive-aptitude/history")
    public List<AdaptiveAptitudeSession> adaptiveHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return adaptiveRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/adaptive-aptitude/start")
    public Map<String, Object> startAdaptiveAptitude(Authentication auth, @RequestBody(required = false) AdaptiveAptitudeStartRequest req) {
        Long userId = (Long) auth.getPrincipal();
        String category = (req != null && req.category() != null && !req.category().isBlank())
                ? req.category().trim().toUpperCase()
                : "ALL";
        int totalQ = (req != null && req.questionCount() != null)
                ? Math.max(3, Math.min(10, req.questionCount()))
                : 5;

        String initialDiff = featureService.recommendInitialDifficulty(userId);
        AptitudeQuestion firstQuestion = featureService.pickNextAdaptiveQuestion(category, initialDiff, Set.of());
        if (firstQuestion == null) {
            throw new IllegalStateException("No aptitude questions available in the question bank.");
        }

        AdaptiveAptitudeSession session = new AdaptiveAptitudeSession();
        session.setUserId(userId);
        session.setFocusCategory(category);
        session.setCurrentDifficulty(firstQuestion.getDifficulty() != null ? firstQuestion.getDifficulty() : initialDiff);
        session.setTargetQuestions(totalQ);
        session.setAskedQuestionIds(String.valueOf(firstQuestion.getId()));
        session.setCurrentQuestionId(firstQuestion.getId());
        AdaptiveAptitudeSession saved = adaptiveRepo.save(session);

        return Map.of("session", saved, "question", featureService.toPublicAptitudeQuestion(firstQuestion));
    }

    @PostMapping("/adaptive-aptitude/answer")
    public Map<String, Object> answerAdaptiveAptitude(Authentication auth, @Valid @RequestBody AdaptiveAptitudeAnswerRequest req) {
        Long userId = (Long) auth.getPrincipal();
        AdaptiveAptitudeSession session = adaptiveRepo.findById(req.sessionId())
                .filter(s -> s.getUserId().equals(userId))
                .orElseThrow();

        if ("COMPLETED".equals(session.getStatus())) {
            throw new IllegalArgumentException("This adaptive test session is already completed.");
        }

        AptitudeQuestion currentQ = aptitudeQuestionRepo.findById(req.questionId()).orElseThrow();
        String chosen = req.selectedOption().trim().toUpperCase();
        boolean isCorrect = currentQ.getCorrectOption().equalsIgnoreCase(chosen);
        String previousDifficulty = session.getCurrentDifficulty();
        String nextDifficulty = adjustDifficulty(previousDifficulty, isCorrect);

        int answered = session.getAnsweredCount() + 1;
        int correctCount = session.getCorrectCount() + (isCorrect ? 1 : 0);
        double scorePercent = Math.round((correctCount * 1000.0) / answered) / 10.0;

        session.setAnsweredCount(answered);
        session.setCorrectCount(correctCount);
        session.setScorePercent(scorePercent);
        session.setCurrentDifficulty(nextDifficulty);

        Set<Long> askedIds = parseAskedIds(session.getAskedQuestionIds());
        askedIds.add(currentQ.getId());

        AptitudeQuestion nextQ = null;
        boolean finished = answered >= session.getTargetQuestions();
        if (!finished) {
            nextQ = featureService.pickNextAdaptiveQuestion(session.getFocusCategory(), nextDifficulty, askedIds);
            if (nextQ == null) {
                finished = true;
            } else {
                askedIds.add(nextQ.getId());
                session.setAskedQuestionIds(askedIds.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse(""));
                session.setCurrentQuestionId(nextQ.getId());
            }
        }

        if (finished) {
            session.setStatus("COMPLETED");
            session.setCompletedAt(Instant.now());
            session.setCurrentQuestionId(null);

            AptitudeAttempt attempt = new AptitudeAttempt();
            attempt.setUserId(userId);
            attempt.setCategory("ADAPTIVE_" + session.getFocusCategory());
            attempt.setTotalQuestions(answered);
            attempt.setCorrectAnswers(correctCount);
            attempt.setScorePercent(scorePercent);
            aptitudeAttemptRepo.save(attempt);

            int pts = scorePercent >= 80.0 ? 30 : 20;
            gamificationService.recordDailyActivity(userId, pts);
            progressService.recalculateReadiness(userId);
        }

        AdaptiveAptitudeSession saved = adaptiveRepo.save(session);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("correct", isCorrect);
        res.put("correctOption", currentQ.getCorrectOption());
        res.put("explanation", currentQ.getExplanation());
        res.put("previousDifficulty", previousDifficulty);
        res.put("nextDifficulty", nextDifficulty);
        res.put("completed", finished);
        res.put("session", saved);
        res.put("nextQuestion", finished ? null : featureService.toPublicAptitudeQuestion(nextQ));
        return res;
    }

    // --- 5. Group Discussion Simulator ---

    @GetMapping("/gd/history")
    public List<GroupDiscussionSession> gdHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return gdRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/gd/start")
    public Map<String, Object> startGd(Authentication auth, @Valid @RequestBody GroupDiscussionStartRequest req) {
        Long userId = (Long) auth.getPrincipal();
        String topic = req.topic().trim();
        String stance = (req.stance() != null && !req.stance().isBlank()) ? req.stance().trim() : "BALANCED";

        String prompt = String.format(
                "Simulate the start of a campus placement Group Discussion on the topic: '%s'. "
                        + "Write short opening remarks from two realistic peer candidates: Aarav (supportive view) and Meera (practical counterpoint), "
                        + "and invite the user candidate (taking a %s approach) to share their opening point.",
                topic, stance
        );
        String opening = geminiService.generateText(prompt);

        GroupDiscussionSession session = new GroupDiscussionSession();
        session.setUserId(userId);
        session.setTopic(topic);
        session.setStance(stance);
        session.setTranscript(opening);
        session.setStatus("IN_PROGRESS");
        GroupDiscussionSession saved = gdRepo.save(session);

        return Map.of("sessionId", saved.getId(), "discussion", opening);
    }

    @PostMapping("/gd/reply")
    public Map<String, Object> replyGd(Authentication auth, @Valid @RequestBody GroupDiscussionReplyRequest req) {
        Long userId = (Long) auth.getPrincipal();
        if (!req.finish() && (req.contribution() == null || req.contribution().isBlank())) {
            throw new IllegalArgumentException("Please enter your GD point before submitting.");
        }
        GroupDiscussionSession session = gdRepo.findById(req.sessionId())
                .filter(s -> s.getUserId().equals(userId))
                .orElseThrow();

        String studentPoint = req.contribution() != null ? req.contribution().trim() : "[Finished & Summarize]";
        String updatedTranscript = session.getTranscript() + "\nYou: " + studentPoint;

        if (req.finish()) {
            String evalPrompt = String.format(
                    "Act as a campus placement GD Moderator. Evaluate the participant labeled 'You' on topic '%s'.\n\n%s\n\n"
                            + "Score clarity, structured examples, respectful engagement, and leadership, and end with 'SCORE: <0-100>'.",
                    session.getTopic(), updatedTranscript
            );
            String feedback = geminiService.generateText(evalPrompt);
            int score = extractScore(feedback, 77);

            session.setTranscript(updatedTranscript);
            session.setAiFeedback(feedback);
            session.setOverallScore(score);
            session.setStatus("COMPLETED");
            gdRepo.save(session);
            gamificationService.recordDailyActivity(userId, 25);
            progressService.recalculateReadiness(userId);

            return Map.of("feedback", feedback, "overallScore", score, "status", "COMPLETED");
        } else {
            String replyPrompt = String.format(
                    "Continue this campus placement Group Discussion on '%s'. "
                            + "Have Aarav or Meera briefly respond to 'You' (either building on their point or adding a nuanced counter-example) and invite 'You' to respond again.\n\n%s",
                    session.getTopic(), updatedTranscript
            );
            String peerReply = geminiService.generateText(replyPrompt);
            session.setTranscript(updatedTranscript + "\n" + peerReply);
            gdRepo.save(session);
            return Map.of("discussion", peerReply, "status", "IN_PROGRESS");
        }
    }

    // --- 6. Interview Revision Mode ---

    @GetMapping("/revision/overview")
    public Map<String, Object> getRevisionOverview(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return featureService.buildRevisionOverview(userId);
    }

    @PostMapping("/revision/mark/{questionId}")
    public Map<String, Object> markRevisionDone(Authentication auth, @PathVariable Long questionId) {
        Long userId = (Long) auth.getPrincipal();
        CompanyQuestion q = companyQuestionRepo.findById(questionId).orElseThrow();
        Optional<StudentQuestionProgress> existing = progressRepo.findByStudentIdAndQuestionId(userId, questionId);
        if (existing.isEmpty() || !Boolean.TRUE.equals(existing.get().getPracticed())) {
            StudentQuestionProgress p = existing.orElseGet(StudentQuestionProgress::new);
            p.setStudentId(userId);
            p.setQuestionId(questionId);
            p.setCompanyId(q.getCompanyId());
            p.setPracticed(true);
            p.setPracticedAt(Instant.now());
            progressRepo.save(p);
            gamificationService.recordDailyActivity(userId, 10);
            progressService.recalculateReadiness(userId);
        }
        return Map.of("questionId", questionId, "practiced", true);
    }

    // --- Helpers ---

    private PlacementDriveSession ownedDrive(Long driveId, Long userId) {
        return driveRepo.findById(driveId)
                .filter(d -> d.getUserId().equals(userId))
                .orElseThrow();
    }

    private CompanyPrepModule resolveCompany(Long companyId, String companyName) {
        if (companyId != null) {
            return companyRepo.findById(companyId).orElse(null);
        }
        if (companyName != null && !companyName.isBlank()) {
            List<CompanyPrepModule> matches = companyRepo.findByCompanyName(companyName.trim().toUpperCase());
            if (!matches.isEmpty()) return matches.get(0);
        }
        List<CompanyPrepModule> all = companyRepo.findAll();
        return all.isEmpty() ? null : all.get(0);
    }

    private String pickCodingPromptForCompany(CompanyPrepModule company) {
        if (company != null) {
            for (CompanyQuestion cq : companyQuestionRepo.findByCompanyIdOrderByIdDesc(company.getId())) {
                if ("CODING".equalsIgnoreCase(cq.getQuestionType())) {
                    return cq.getQuestionText();
                }
            }
        }
        List<CodingProblem> problems = codingProblemRepo.findAll();
        if (!problems.isEmpty()) {
            CodingProblem p = problems.get(0);
            return p.getTitle() + ": " + p.getDescription();
        }
        return "Write a function to check if two strings are anagrams and analyze time complexity.";
    }

    private String adjustDifficulty(String current, boolean correct) {
        String norm = current != null ? current.toUpperCase() : "MEDIUM";
        if (correct) {
            return switch (norm) {
                case "EASY" -> "MEDIUM";
                case "MEDIUM", "HARD" -> "HARD";
                default -> "MEDIUM";
            };
        }
        return switch (norm) {
            case "HARD" -> "MEDIUM";
            case "MEDIUM", "EASY" -> "EASY";
            default -> "EASY";
        };
    }

    private Set<Long> parseAskedIds(String raw) {
        Set<Long> ids = new LinkedHashSet<>();
        if (raw == null || raw.isBlank()) return ids;
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                ids.add(Long.parseLong(part.trim()));
            }
        }
        return ids;
    }

    private int extractScore(String text, int fallback) {
        if (text == null) return fallback;
        Matcher m = SCORE_PATTERN.matcher(text);
        if (m.find()) {
            int val = Integer.parseInt(m.group(1));
            return Math.max(0, Math.min(100, val));
        }
        return fallback;
    }
}

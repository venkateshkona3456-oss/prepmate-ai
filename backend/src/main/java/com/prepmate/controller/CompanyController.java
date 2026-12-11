package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.CompanyTaskCreateRequest;
import com.prepmate.model.*;
import com.prepmate.repository.*;
import com.prepmate.service.GamificationService;
import com.prepmate.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyPrepModuleRepository repo;
    private final CompanyQuestionRepository questionRepo;
    private final StudentTargetCompanyRepository targetRepo;
    private final StudentSavedQuestionRepository savedRepo;
    private final StudentQuestionProgressRepository progressRepo;
    private final StudentCompanyTaskRepository companyTaskRepo;
    private final AdminTaskRepository adminTaskRepo;
    private final StudentTaskCompletionRepository completionRepo;
    private final GamificationService gamificationService;
    private final ProgressService progressService;

    public CompanyController(
            CompanyPrepModuleRepository repo,
            CompanyQuestionRepository questionRepo,
            StudentTargetCompanyRepository targetRepo,
            StudentSavedQuestionRepository savedRepo,
            StudentQuestionProgressRepository progressRepo,
            StudentCompanyTaskRepository companyTaskRepo,
            AdminTaskRepository adminTaskRepo,
            StudentTaskCompletionRepository completionRepo,
            GamificationService gamificationService,
            ProgressService progressService
    ) {
        this.repo = repo;
        this.questionRepo = questionRepo;
        this.targetRepo = targetRepo;
        this.savedRepo = savedRepo;
        this.progressRepo = progressRepo;
        this.companyTaskRepo = companyTaskRepo;
        this.adminTaskRepo = adminTaskRepo;
        this.completionRepo = completionRepo;
        this.gamificationService = gamificationService;
        this.progressService = progressService;
    }

    @GetMapping
    public List<CompanyPrepModule> getModules(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search
    ) {
        if (company != null && !company.isBlank() && !company.equalsIgnoreCase("ALL")) {
            return repo.findByCompanyName(company.toUpperCase());
        }
        List<CompanyPrepModule> list = (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL"))
                ? repo.findByCategoryOrderByCompanyNameAsc(category.toUpperCase())
                : repo.findAll();

        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            list = list.stream()
                    .filter(m -> containsIgnoreCase(m.getCompanyName(), q)
                            || containsIgnoreCase(m.getTrackName(), q)
                            || containsIgnoreCase(m.getRequiredSkills(), q)
                            || containsIgnoreCase(m.getKeyTopics(), q))
                    .toList();
        }
        return list;
    }

    @GetMapping("/catalog")
    public Map<String, Object> getCatalog(
            Authentication auth,
            @RequestParam(required = false, defaultValue = "ALL") String category,
            @RequestParam(required = false, defaultValue = "") String search,
            @RequestParam(required = false, defaultValue = "ALL") String difficulty,
            @RequestParam(required = false, defaultValue = "false") boolean targetsOnly,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "24") int size
    ) {
        Long studentId = (Long) auth.getPrincipal();
        Set<Long> targetIds = targetRepo.findByStudentId(studentId).stream()
                .map(StudentTargetCompany::getCompanyId)
                .collect(Collectors.toSet());
        Set<Long> savedQuestionIds = savedRepo.findByStudentIdOrderBySavedAtDesc(studentId).stream()
                .map(StudentSavedQuestion::getQuestionId)
                .collect(Collectors.toSet());
        Set<Long> practicedQuestionIds = progressRepo.findByStudentId(studentId).stream()
                .filter(p -> Boolean.TRUE.equals(p.getPracticed()))
                .map(StudentQuestionProgress::getQuestionId)
                .collect(Collectors.toSet());

        List<CompanyPrepModule> all = repo.findAll();
        long prodCount = all.stream().filter(m -> "PRODUCT_BASED".equalsIgnoreCase(m.getCategory())).count();
        long servCount = all.stream().filter(m -> "SERVICE_BASED".equalsIgnoreCase(m.getCategory())).count();
        long startupCount = all.stream().filter(m -> "STARTUPS".equalsIgnoreCase(m.getCategory())).count();

        String q = search.trim().toLowerCase();
        List<CompanyPrepModule> filtered = all.stream()
                .filter(m -> category.equalsIgnoreCase("ALL") || category.equalsIgnoreCase(m.getCategory()))
                .filter(m -> difficulty.equalsIgnoreCase("ALL") || difficulty.equalsIgnoreCase(m.getDifficultyLevel()))
                .filter(m -> !targetsOnly || targetIds.contains(m.getId()))
                .filter(m -> q.isEmpty()
                        || containsIgnoreCase(m.getCompanyName(), q)
                        || containsIgnoreCase(m.getTrackName(), q)
                        || containsIgnoreCase(m.getRequiredSkills(), q)
                        || containsIgnoreCase(m.getDescription(), q)
                        || containsIgnoreCase(m.getFresherRoles(), q))
                .toList();

        int safeSize = Math.max(1, Math.min(100, size));
        int totalElements = filtered.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / safeSize));
        int safePage = Math.max(0, Math.min(page, totalPages - 1));
        int from = safePage * safeSize;
        int to = Math.min(from + safeSize, totalElements);

        List<CompanyPrepModule> pageItems = from < to ? filtered.subList(from, to) : List.of();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("items", pageItems);
        res.put("page", safePage);
        res.put("size", safeSize);
        res.put("totalElements", totalElements);
        res.put("totalPages", totalPages);
        res.put("categoryCounts", Map.of(
                "ALL", all.size(),
                "PRODUCT_BASED", prodCount,
                "SERVICE_BASED", servCount,
                "STARTUPS", startupCount
        ));
        res.put("targetCompanyIds", targetIds);
        res.put("savedQuestionsCount", savedQuestionIds.size());
        res.put("practicedQuestionsCount", practicedQuestionIds.size());
        return res;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCompanyDetail(Authentication auth, @PathVariable Long id) {
        Long studentId = (Long) auth.getPrincipal();
        CompanyPrepModule company = repo.findById(id).orElse(null);
        if (company == null) {
            return ResponseEntity.notFound().build();
        }

        List<CompanyQuestion> questions = questionRepo.findByCompanyIdOrderByIdDesc(id);
        Set<Long> savedIds = savedRepo.findByStudentIdOrderBySavedAtDesc(studentId).stream()
                .map(StudentSavedQuestion::getQuestionId)
                .collect(Collectors.toSet());
        Set<Long> practicedIds = progressRepo.findByStudentIdAndCompanyId(studentId, id).stream()
                .filter(p -> Boolean.TRUE.equals(p.getPracticed()))
                .map(StudentQuestionProgress::getQuestionId)
                .collect(Collectors.toSet());
        boolean isTarget = targetRepo.findByStudentIdAndCompanyId(studentId, id).isPresent();

        List<Map<String, Object>> questionDtos = new ArrayList<>();
        for (CompanyQuestion q : questions) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", q.getId());
            row.put("companyId", q.getCompanyId());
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
            row.put("saved", savedIds.contains(q.getId()));
            row.put("practiced", practicedIds.contains(q.getId()));
            questionDtos.add(row);
        }

        List<StudentCompanyTask> tasks = companyTaskRepo.findByStudentIdAndCompanyIdOrderByCreatedAtDesc(studentId, id);
        List<AdminTask> companyAdminTasks = adminTaskRepo.findByCompanyIdAndActiveTrueOrderByCreatedAtDesc(id);
        Map<Long, StudentTaskCompletion> completionMap = completionRepo.findByStudentId(studentId).stream()
                .collect(Collectors.toMap(StudentTaskCompletion::getAdminTaskId, c -> c, (a, b) -> a));
        List<Map<String, Object>> adminTaskDtos = new ArrayList<>();
        for (AdminTask at : companyAdminTasks) {
            StudentTaskCompletion comp = completionMap.get(at.getId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", at.getId());
            row.put("companyId", at.getCompanyId());
            row.put("title", at.getTitle());
            row.put("description", at.getDescription());
            row.put("category", at.getCategory());
            row.put("frequency", at.getFrequency());
            row.put("estimatedMinutes", at.getEstimatedMinutes());
            row.put("points", at.getPoints());
            row.put("dueDate", at.getDueDate());
            row.put("completed", comp != null && Boolean.TRUE.equals(comp.getCompleted()));
            adminTaskDtos.add(row);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("company", company);
        res.put("isTarget", isTarget);
        res.put("questions", questionDtos);
        res.put("totalQuestions", questions.size());
        res.put("practicedCount", practicedIds.size());
        res.put("tasks", tasks);
        res.put("adminTasks", adminTaskDtos);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{id}/target")
    public ResponseEntity<Map<String, Object>> toggleTargetCompany(Authentication auth, @PathVariable Long id) {
        Long studentId = (Long) auth.getPrincipal();
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Optional<StudentTargetCompany> existing = targetRepo.findByStudentIdAndCompanyId(studentId, id);
        boolean isTarget;
        if (existing.isPresent()) {
            targetRepo.delete(existing.get());
            isTarget = false;
        } else {
            StudentTargetCompany tc = new StudentTargetCompany();
            tc.setStudentId(studentId);
            tc.setCompanyId(id);
            targetRepo.save(tc);
            isTarget = true;
        }
        return ResponseEntity.ok(Map.of("companyId", id, "isTarget", isTarget));
    }

    @PostMapping("/questions/{questionId}/save")
    public ResponseEntity<Map<String, Object>> toggleSaveQuestion(Authentication auth, @PathVariable Long questionId) {
        Long studentId = (Long) auth.getPrincipal();
        if (!questionRepo.existsById(questionId)) {
            return ResponseEntity.notFound().build();
        }
        Optional<StudentSavedQuestion> existing = savedRepo.findByStudentIdAndQuestionId(studentId, questionId);
        boolean saved;
        if (existing.isPresent()) {
            savedRepo.delete(existing.get());
            saved = false;
        } else {
            StudentSavedQuestion sq = new StudentSavedQuestion();
            sq.setStudentId(studentId);
            sq.setQuestionId(questionId);
            savedRepo.save(sq);
            saved = true;
        }
        return ResponseEntity.ok(Map.of("questionId", questionId, "saved", saved));
    }

    @GetMapping("/saved-questions")
    public List<Map<String, Object>> getSavedQuestions(Authentication auth) {
        Long studentId = (Long) auth.getPrincipal();
        List<StudentSavedQuestion> savedList = savedRepo.findByStudentIdOrderBySavedAtDesc(studentId);
        Map<Long, CompanyPrepModule> companyMap = repo.findAll().stream()
                .collect(Collectors.toMap(CompanyPrepModule::getId, c -> c, (a, b) -> a));

        List<Map<String, Object>> out = new ArrayList<>();
        for (StudentSavedQuestion s : savedList) {
            CompanyQuestion q = questionRepo.findById(s.getQuestionId()).orElse(null);
            if (q == null) continue;
            CompanyPrepModule comp = companyMap.get(q.getCompanyId());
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
            out.add(row);
        }
        return out;
    }

    @PostMapping("/questions/{questionId}/practice")
    public ResponseEntity<Map<String, Object>> markPracticed(Authentication auth, @PathVariable Long questionId) {
        Long studentId = (Long) auth.getPrincipal();
        CompanyQuestion q = questionRepo.findById(questionId).orElse(null);
        if (q == null) {
            return ResponseEntity.notFound().build();
        }
        Optional<StudentQuestionProgress> existing = progressRepo.findByStudentIdAndQuestionId(studentId, questionId);
        boolean practiced;
        if (existing.isPresent()) {
            StudentQuestionProgress p = existing.get();
            practiced = !Boolean.TRUE.equals(p.getPracticed());
            p.setPracticed(practiced);
            p.setPracticedAt(Instant.now());
            progressRepo.save(p);
        } else {
            StudentQuestionProgress p = new StudentQuestionProgress();
            p.setStudentId(studentId);
            p.setQuestionId(questionId);
            p.setCompanyId(q.getCompanyId());
            p.setPracticed(true);
            progressRepo.save(p);
            practiced = true;
            gamificationService.recordDailyActivity(studentId, 10);
            progressService.recalculateReadiness(studentId);
        }
        return ResponseEntity.ok(Map.of("questionId", questionId, "practiced", practiced));
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<?> createCompanyTask(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody CompanyTaskCreateRequest req
    ) {
        Long studentId = (Long) auth.getPrincipal();
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        StudentCompanyTask task = new StudentCompanyTask();
        task.setStudentId(studentId);
        task.setCompanyId(id);
        task.setTitle(req.title().trim());
        task.setFrequency(req.frequency() != null && !req.frequency().isBlank()
                ? req.frequency().trim().toUpperCase() : "DAILY");
        task.setCompleted(false);
        task.setTaskDate(LocalDate.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(companyTaskRepo.save(task));
    }

    @PatchMapping("/tasks/{taskId}/toggle")
    public ResponseEntity<?> toggleCompanyTask(Authentication auth, @PathVariable Long taskId) {
        Long studentId = (Long) auth.getPrincipal();
        return companyTaskRepo.findById(taskId)
                .filter(t -> t.getStudentId().equals(studentId))
                .map(t -> {
                    boolean next = !Boolean.TRUE.equals(t.getCompleted());
                    t.setCompleted(next);
                    StudentCompanyTask saved = companyTaskRepo.save(t);
                    if (next) {
                        gamificationService.recordDailyActivity(studentId, 15);
                        progressService.recalculateReadiness(studentId);
                    }
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteCompanyTask(Authentication auth, @PathVariable Long taskId) {
        Long studentId = (Long) auth.getPrincipal();
        return companyTaskRepo.findById(taskId)
                .filter(t -> t.getStudentId().equals(studentId))
                .map(t -> {
                    companyTaskRepo.delete(t);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase().contains(needle);
    }
}

package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.*;
import com.prepmate.model.*;
import com.prepmate.repository.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepo;
    private final CompanyPrepModuleRepository companyRepo;
    private final AptitudeQuestionRepository aptitudeRepo;
    private final AptitudeAttemptRepository attemptRepo;
    private final CodingProblemRepository codingRepo;
    private final CodingSubmissionRepository submissionRepo;
    private final MockInterviewRepository interviewRepo;
    private final ResumeAnalysisRepository resumeRepo;
    private final AdminTaskRepository adminTaskRepo;
    private final StudentTaskCompletionRepository completionRepo;
    private final PlacementNotificationRepository notificationRepo;
    private final StudentAchievementRepository achievementRepo;
    private final CompanyQuestionRepository companyQuestionRepo;
    private final StudentTargetCompanyRepository targetCompanyRepo;
    private final StudentSavedQuestionRepository savedQuestionRepo;
    private final StudentQuestionProgressRepository questionProgressRepo;
    private final StudentCompanyTaskRepository companyTaskRepo;

    public AdminController(
            UserRepository userRepo,
            CompanyPrepModuleRepository companyRepo,
            AptitudeQuestionRepository aptitudeRepo,
            AptitudeAttemptRepository attemptRepo,
            CodingProblemRepository codingRepo,
            CodingSubmissionRepository submissionRepo,
            MockInterviewRepository interviewRepo,
            ResumeAnalysisRepository resumeRepo,
            AdminTaskRepository adminTaskRepo,
            StudentTaskCompletionRepository completionRepo,
            PlacementNotificationRepository notificationRepo,
            StudentAchievementRepository achievementRepo,
            CompanyQuestionRepository companyQuestionRepo,
            StudentTargetCompanyRepository targetCompanyRepo,
            StudentSavedQuestionRepository savedQuestionRepo,
            StudentQuestionProgressRepository questionProgressRepo,
            StudentCompanyTaskRepository companyTaskRepo
    ) {
        this.userRepo = userRepo;
        this.companyRepo = companyRepo;
        this.aptitudeRepo = aptitudeRepo;
        this.attemptRepo = attemptRepo;
        this.codingRepo = codingRepo;
        this.submissionRepo = submissionRepo;
        this.interviewRepo = interviewRepo;
        this.resumeRepo = resumeRepo;
        this.adminTaskRepo = adminTaskRepo;
        this.completionRepo = completionRepo;
        this.notificationRepo = notificationRepo;
        this.achievementRepo = achievementRepo;
        this.companyQuestionRepo = companyQuestionRepo;
        this.targetCompanyRepo = targetCompanyRepo;
        this.savedQuestionRepo = savedQuestionRepo;
        this.questionProgressRepo = questionProgressRepo;
        this.companyTaskRepo = companyTaskRepo;
    }

    // --- Overview & Reports ---
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        List<User> students = userRepo.findByRoleOrderByCreatedAtDesc("STUDENT");
        List<AdminTask> tasks = adminTaskRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(t -> t.getCompanyId() == null)
                .toList();

        long activeStudents = students.stream().filter(s -> !Boolean.FALSE.equals(s.getActive())).count();
        double avgReadiness = students.stream()
                .mapToInt(s -> s.getReadinessScore() != null ? s.getReadinessScore() : 0)
                .average().orElse(0.0);
        double avgStreak = students.stream()
                .mapToInt(s -> s.getStreakDays() != null ? s.getStreakDays() : 0)
                .average().orElse(0.0);

        List<Map<String, Object>> taskReports = new ArrayList<>();
        long totalCompletions = 0;
        for (AdminTask task : tasks) {
            long doneCount = completionRepo.countByAdminTaskIdAndCompletedTrue(task.getId());
            totalCompletions += doneCount;
            double rate = students.isEmpty() ? 0.0 : (doneCount * 100.0) / students.size();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("taskId", task.getId());
            row.put("title", task.getTitle());
            row.put("frequency", task.getFrequency());
            row.put("category", task.getCategory());
            row.put("completedCount", doneCount);
            row.put("totalStudents", students.size());
            row.put("completionRate", Math.round(rate));
            taskReports.add(row);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("totalStudents", students.size());
        res.put("activeStudents", activeStudents);
        res.put("totalCompanies", companyRepo.count());
        res.put("totalAptitudeQuestions", aptitudeRepo.count());
        res.put("totalCodingProblems", codingRepo.count());
        res.put("totalAdminTasks", tasks.size());
        res.put("totalNotifications", notificationRepo.count());
        res.put("avgReadinessScore", Math.round(avgReadiness));
        res.put("avgStreakDays", Math.round(avgStreak * 10.0) / 10.0);
        res.put("totalTaskCompletions", totalCompletions);
        res.put("taskCompletionReports", taskReports);
        res.put("studentReports", buildStudentSummaries(students));
        return res;
    }

    // --- Companies CRUD ---
    @GetMapping("/companies")
    public List<CompanyPrepModule> listCompanies(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search
    ) {
        List<CompanyPrepModule> list = (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL"))
                ? companyRepo.findByCategoryOrderByCompanyNameAsc(category.toUpperCase())
                : companyRepo.findAll();

        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            list = list.stream()
                    .filter(m -> (m.getCompanyName() != null && m.getCompanyName().toLowerCase().contains(q))
                            || (m.getTrackName() != null && m.getTrackName().toLowerCase().contains(q)))
                    .toList();
        }
        return list;
    }

    @PostMapping("/companies")
    public ResponseEntity<CompanyPrepModule> createCompany(@Valid @RequestBody CompanyModuleRequest req) {
        CompanyPrepModule m = new CompanyPrepModule();
        applyCompany(m, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(companyRepo.save(m));
    }

    @PutMapping("/companies/{id}")
    public CompanyPrepModule updateCompany(@PathVariable Long id, @Valid @RequestBody CompanyModuleRequest req) {
        CompanyPrepModule m = companyRepo.findById(id).orElseThrow();
        applyCompany(m, req);
        return companyRepo.save(m);
    }

    @DeleteMapping("/companies/{id}")
    @Transactional
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        if (!companyRepo.existsById(id)) return ResponseEntity.notFound().build();
        List<CompanyQuestion> questions = companyQuestionRepo.findByCompanyIdOrderByIdDesc(id);
        for (CompanyQuestion q : questions) {
            savedQuestionRepo.deleteByQuestionId(q.getId());
            questionProgressRepo.deleteByQuestionId(q.getId());
        }
        companyQuestionRepo.deleteByCompanyId(id);
        targetCompanyRepo.deleteByCompanyId(id);
        questionProgressRepo.deleteByCompanyId(id);
        companyTaskRepo.deleteByCompanyId(id);
        adminTaskRepo.deleteByCompanyId(id);
        companyRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyCompany(CompanyPrepModule m, CompanyModuleRequest req) {
        m.setCompanyName(req.companyName().trim().toUpperCase());
        m.setCategory(req.category() != null && !req.category().isBlank()
                ? req.category().trim().toUpperCase()
                : (m.getCategory() != null ? m.getCategory() : "SERVICE_BASED"));
        if (req.logoUrl() != null) m.setLogoUrl(req.logoUrl().trim());
        if (req.description() != null) m.setDescription(req.description().trim());
        if (req.officialWebsite() != null) m.setOfficialWebsite(req.officialWebsite().trim());
        if (req.careersPageUrl() != null) m.setCareersPageUrl(req.careersPageUrl().trim());
        m.setTrackName(req.trackName().trim());
        if (req.fresherRoles() != null) m.setFresherRoles(req.fresherRoles().trim());
        if (req.jobDescription() != null) m.setJobDescription(req.jobDescription().trim());
        if (req.requiredSkills() != null) m.setRequiredSkills(req.requiredSkills().trim());
        if (req.eligibilityCriteria() != null) m.setEligibilityCriteria(req.eligibilityCriteria().trim());
        if (req.selectionProcess() != null) m.setSelectionProcess(req.selectionProcess().trim());
        if (req.interviewRounds() != null) m.setInterviewRounds(req.interviewRounds().trim());
        if (req.interviewRoundsDetailed() != null) m.setInterviewRoundsDetailed(req.interviewRoundsDetailed().trim());
        if (req.preparationRoadmap() != null) m.setPreparationRoadmap(req.preparationRoadmap().trim());
        if (req.difficultyLevel() != null && !req.difficultyLevel().isBlank()) {
            m.setDifficultyLevel(req.difficultyLevel().trim().toUpperCase());
        }
        m.setExamPattern(req.examPattern().trim());
        m.setKeyTopics(req.keyTopics().trim());
        m.setSampleQuestions(req.sampleQuestions().trim());
        m.setTips(req.tips().trim());
    }

    // --- Company Interview / Practice Questions CRUD ---
    @GetMapping("/companies/{companyId}/questions")
    public List<CompanyQuestion> listCompanyQuestions(@PathVariable Long companyId) {
        return companyQuestionRepo.findByCompanyIdOrderByIdDesc(companyId);
    }

    @PostMapping("/companies/{companyId}/questions")
    public ResponseEntity<CompanyQuestion> createCompanyQuestion(
            @PathVariable Long companyId,
            @Valid @RequestBody CompanyQuestionRequest req
    ) {
        if (!companyRepo.existsById(companyId)) return ResponseEntity.notFound().build();
        CompanyQuestion q = new CompanyQuestion();
        q.setCompanyId(companyId);
        applyCompanyQuestion(q, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(companyQuestionRepo.save(q));
    }

    @PutMapping("/companies/questions/{questionId}")
    public CompanyQuestion updateCompanyQuestion(
            @PathVariable Long questionId,
            @Valid @RequestBody CompanyQuestionRequest req
    ) {
        CompanyQuestion q = companyQuestionRepo.findById(questionId).orElseThrow();
        applyCompanyQuestion(q, req);
        return companyQuestionRepo.save(q);
    }

    @DeleteMapping("/companies/questions/{questionId}")
    @Transactional
    public ResponseEntity<Void> deleteCompanyQuestion(@PathVariable Long questionId) {
        if (!companyQuestionRepo.existsById(questionId)) return ResponseEntity.notFound().build();
        savedQuestionRepo.deleteByQuestionId(questionId);
        questionProgressRepo.deleteByQuestionId(questionId);
        companyQuestionRepo.deleteById(questionId);
        return ResponseEntity.noContent().build();
    }

    private void applyCompanyQuestion(CompanyQuestion q, CompanyQuestionRequest req) {
        q.setQuestionType(req.questionType().trim().toUpperCase());
        q.setDifficulty(req.difficulty() != null && !req.difficulty().isBlank()
                ? req.difficulty().trim().toUpperCase() : "MEDIUM");
        q.setQuestionText(req.questionText().trim());
        q.setAnswerText(req.answerText().trim());
        q.setExplanation(req.explanation() != null ? req.explanation().trim() : "");
        q.setJavaSolution(req.javaSolution() != null && !req.javaSolution().isBlank() ? req.javaSolution().trim() : null);
        q.setPythonSolution(req.pythonSolution() != null && !req.pythonSolution().isBlank() ? req.pythonSolution().trim() : null);
        q.setSqlSolution(req.sqlSolution() != null && !req.sqlSolution().isBlank() ? req.sqlSolution().trim() : null);
        q.setInterviewDate(req.interviewDate());
        q.setSourceType(req.sourceType() != null && !req.sourceType().isBlank()
                ? req.sourceType().trim().toUpperCase() : "ADMIN_ADDED");
        String defaultSourceLabel = switch (q.getSourceType()) {
            case "COMMUNITY_REPORTED" -> "Community-reported interview question";
            case "STUDY_PRACTICE" -> "PrepMate Study Practice Bank";
            default -> "Admin-verified placement question";
        };
        q.setSourceLabel(req.sourceLabel() != null && !req.sourceLabel().isBlank()
                ? req.sourceLabel().trim()
                : defaultSourceLabel);
    }

    @GetMapping("/companies/{companyId}/tasks")
    public List<Map<String, Object>> listCompanyAdminTasks(@PathVariable Long companyId) {
        long studentCount = userRepo.countByRole("STUDENT");
        List<AdminTask> tasks = adminTaskRepo.findByCompanyIdOrderByCreatedAtDesc(companyId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (AdminTask t : tasks) {
            long completed = completionRepo.countByAdminTaskIdAndCompletedTrue(t.getId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", t.getId());
            item.put("companyId", t.getCompanyId());
            item.put("title", t.getTitle());
            item.put("description", t.getDescription());
            item.put("category", t.getCategory());
            item.put("frequency", t.getFrequency());
            item.put("estimatedMinutes", t.getEstimatedMinutes());
            item.put("points", t.getPoints());
            item.put("dueDate", t.getDueDate());
            item.put("active", t.getActive());
            item.put("completedCount", completed);
            item.put("totalStudents", studentCount);
            result.add(item);
        }
        return result;
    }

    // --- Aptitude Questions CRUD ---
    @GetMapping("/aptitude")
    public List<AptitudeQuestion> listAptitude() {
        return aptitudeRepo.findAll();
    }

    @PostMapping("/aptitude")
    public ResponseEntity<AptitudeQuestion> createAptitude(@Valid @RequestBody AptitudeQuestionRequest req) {
        AptitudeQuestion q = new AptitudeQuestion();
        applyAptitude(q, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(aptitudeRepo.save(q));
    }

    @PutMapping("/aptitude/{id}")
    public AptitudeQuestion updateAptitude(@PathVariable Long id, @Valid @RequestBody AptitudeQuestionRequest req) {
        AptitudeQuestion q = aptitudeRepo.findById(id).orElseThrow();
        applyAptitude(q, req);
        return aptitudeRepo.save(q);
    }

    @DeleteMapping("/aptitude/{id}")
    public ResponseEntity<Void> deleteAptitude(@PathVariable Long id) {
        if (!aptitudeRepo.existsById(id)) return ResponseEntity.notFound().build();
        aptitudeRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyAptitude(AptitudeQuestion q, AptitudeQuestionRequest req) {
        q.setCategory(req.category().trim().toUpperCase());
        q.setTopic(req.topic().trim());
        q.setDifficulty(req.difficulty().trim().toUpperCase());
        q.setQuestionText(req.questionText().trim());
        q.setOptionA(req.optionA().trim());
        q.setOptionB(req.optionB().trim());
        q.setOptionC(req.optionC().trim());
        q.setOptionD(req.optionD().trim());
        q.setCorrectOption(req.correctOption().trim().toUpperCase());
        q.setExplanation(req.explanation().trim());
    }

    // --- Coding Problems CRUD ---
    @GetMapping("/coding")
    public List<CodingProblem> listCoding() {
        return codingRepo.findAll();
    }

    @PostMapping("/coding")
    public ResponseEntity<CodingProblem> createCoding(@Valid @RequestBody CodingProblemRequest req) {
        CodingProblem p = new CodingProblem();
        applyCoding(p, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(codingRepo.save(p));
    }

    @PutMapping("/coding/{id}")
    public CodingProblem updateCoding(@PathVariable Long id, @Valid @RequestBody CodingProblemRequest req) {
        CodingProblem p = codingRepo.findById(id).orElseThrow();
        applyCoding(p, req);
        return codingRepo.save(p);
    }

    @DeleteMapping("/coding/{id}")
    public ResponseEntity<Void> deleteCoding(@PathVariable Long id) {
        if (!codingRepo.existsById(id)) return ResponseEntity.notFound().build();
        codingRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyCoding(CodingProblem p, CodingProblemRequest req) {
        p.setTitle(req.title().trim());
        p.setLanguage(req.language().trim().toUpperCase());
        p.setDifficulty(req.difficulty().trim().toUpperCase());
        p.setTopic(req.topic().trim());
        p.setDescription(req.description().trim());
        p.setSampleInput(req.sampleInput() != null ? req.sampleInput().trim() : "");
        p.setSampleOutput(req.sampleOutput() != null ? req.sampleOutput().trim() : "");
        p.setStarterCode(req.starterCode());
        p.setSolutionHint(req.solutionHint() != null ? req.solutionHint().trim() : "");
    }

    // --- Admin Daily & Weekly Tasks CRUD ---
    @GetMapping("/tasks")
    public List<Map<String, Object>> listAdminTasks() {
        long studentCount = userRepo.countByRole("STUDENT");
        List<AdminTask> tasks = adminTaskRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(t -> t.getCompanyId() == null)
                .toList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (AdminTask t : tasks) {
            long completed = completionRepo.countByAdminTaskIdAndCompletedTrue(t.getId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", t.getId());
            item.put("title", t.getTitle());
            item.put("description", t.getDescription());
            item.put("category", t.getCategory());
            item.put("frequency", t.getFrequency());
            item.put("estimatedMinutes", t.getEstimatedMinutes());
            item.put("points", t.getPoints());
            item.put("dueDate", t.getDueDate());
            item.put("active", t.getActive());
            item.put("completedCount", completed);
            item.put("totalStudents", studentCount);
            result.add(item);
        }
        return result;
    }

    @PostMapping("/tasks")
    public ResponseEntity<AdminTask> createAdminTask(Authentication auth, @Valid @RequestBody AdminTaskRequest req) {
        Long adminId = (Long) auth.getPrincipal();
        AdminTask task = new AdminTask();
        applyAdminTask(task, req);
        task.setCreatedBy(adminId);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminTaskRepo.save(task));
    }

    @PutMapping("/tasks/{id}")
    public AdminTask updateAdminTask(@PathVariable Long id, @Valid @RequestBody AdminTaskRequest req) {
        AdminTask task = adminTaskRepo.findById(id).orElseThrow();
        applyAdminTask(task, req);
        return adminTaskRepo.save(task);
    }

    @DeleteMapping("/tasks/{id}")
    @Transactional
    public ResponseEntity<Void> deleteAdminTask(@PathVariable Long id) {
        if (!adminTaskRepo.existsById(id)) return ResponseEntity.notFound().build();
        completionRepo.deleteByAdminTaskId(id);
        adminTaskRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyAdminTask(AdminTask task, AdminTaskRequest req) {
        task.setTitle(req.title().trim());
        task.setDescription(req.description() != null ? req.description().trim() : "");
        task.setCategory(req.category().trim().toUpperCase());
        task.setFrequency(req.frequency().trim().toUpperCase());
        task.setEstimatedMinutes(req.estimatedMinutes());
        task.setPoints(req.points());
        task.setDueDate(req.dueDate() != null ? req.dueDate() : LocalDate.now());
        task.setActive(req.active() == null || req.active());
        task.setCompanyId(req.companyId());
    }

    // --- Placement Notifications CRUD ---
    @GetMapping("/notifications")
    public List<PlacementNotification> listNotifications() {
        return notificationRepo.findAllByOrderByPublishedAtDesc();
    }

    @PostMapping("/notifications")
    public ResponseEntity<PlacementNotification> createNotification(@Valid @RequestBody PlacementNotificationRequest req) {
        PlacementNotification n = new PlacementNotification();
        applyNotification(n, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationRepo.save(n));
    }

    @PutMapping("/notifications/{id}")
    public PlacementNotification updateNotification(
            @PathVariable Long id,
            @Valid @RequestBody PlacementNotificationRequest req
    ) {
        PlacementNotification n = notificationRepo.findById(id).orElseThrow();
        applyNotification(n, req);
        return notificationRepo.save(n);
    }

    @DeleteMapping("/notifications/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        if (!notificationRepo.existsById(id)) return ResponseEntity.notFound().build();
        notificationRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyNotification(PlacementNotification n, PlacementNotificationRequest req) {
        n.setTitle(req.title().trim());
        n.setCompany(req.company() != null && !req.company().isBlank() ? req.company().trim().toUpperCase() : "ALL");
        n.setMessage(req.message().trim());
        n.setPriority(req.priority() != null && !req.priority().isBlank() ? req.priority().trim().toUpperCase() : "INFO");
        n.setActive(req.active() == null || req.active());
    }

    // --- Student Management & Progress Monitoring ---
    @GetMapping("/students")
    public List<Map<String, Object>> listStudents() {
        List<User> students = userRepo.findByRoleOrderByCreatedAtDesc("STUDENT");
        return buildStudentSummaries(students);
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<Map<String, Object>> getStudentDetail(@PathVariable Long id) {
        User student = userRepo.findById(id).orElse(null);
        if (student == null || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            return ResponseEntity.notFound().build();
        }
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("student", student);
        detail.put("aptitudeAttempts", attemptRepo.findByUserIdOrderByAttemptedAtDesc(id));
        detail.put("codingSubmissions", submissionRepo.findByUserIdOrderBySubmittedAtDesc(id));
        detail.put("mockInterviews", interviewRepo.findByUserIdOrderByCreatedAtDesc(id));
        detail.put("resumeAnalyses", resumeRepo.findByUserIdOrderByAnalyzedAtDesc(id));
        detail.put("achievements", achievementRepo.findByStudentIdOrderByEarnedAtDesc(id));
        detail.put("adminTasksCompleted", completionRepo.countByStudentIdAndCompletedTrue(id));
        detail.put("adminTasksTotal", adminTaskRepo.findByActiveTrueOrderByCreatedAtDesc().size());
        return ResponseEntity.ok(detail);
    }

    @PatchMapping("/students/{id}")
    public ResponseEntity<User> updateStudent(@PathVariable Long id, @RequestBody StudentStatusRequest req) {
        User student = userRepo.findById(id).orElse(null);
        if (student == null || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            return ResponseEntity.notFound().build();
        }
        if (req.active() != null) student.setActive(req.active());
        if (req.targetRole() != null && !req.targetRole().isBlank()) student.setTargetRole(req.targetRole().trim());
        if (req.streakDays() != null && req.streakDays() >= 0) student.setStreakDays(req.streakDays());
        return ResponseEntity.ok(userRepo.save(student));
    }

    private List<Map<String, Object>> buildStudentSummaries(List<User> students) {
        long activeAdminTasks = adminTaskRepo.findByActiveTrueOrderByCreatedAtDesc().size();
        List<Map<String, Object>> list = new ArrayList<>();
        for (User s : students) {
            List<AptitudeAttempt> apts = attemptRepo.findByUserIdOrderByAttemptedAtDesc(s.getId());
            double avgApt = apts.stream().mapToDouble(AptitudeAttempt::getScorePercent).average().orElse(0.0);
            long codeCount = submissionRepo.findByUserIdOrderBySubmittedAtDesc(s.getId()).size();
            long interviewCount = interviewRepo.findByUserIdOrderByCreatedAtDesc(s.getId()).size();
            long adminDone = completionRepo.countByStudentIdAndCompletedTrue(s.getId());
            long badgesCount = achievementRepo.findByStudentIdOrderByEarnedAtDesc(s.getId()).size();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("fullName", s.getFullName());
            row.put("email", s.getEmail());
            row.put("college", s.getCollege());
            row.put("branch", s.getBranch());
            row.put("graduationYear", s.getGraduationYear());
            row.put("targetRole", s.getTargetRole());
            row.put("streakDays", s.getStreakDays() != null ? s.getStreakDays() : 0);
            row.put("points", s.getPoints() != null ? s.getPoints() : 0);
            row.put("readinessScore", s.getReadinessScore() != null ? s.getReadinessScore() : 45);
            row.put("active", !Boolean.FALSE.equals(s.getActive()));
            row.put("lastActiveDate", s.getLastActiveDate());
            row.put("aptitudeCount", apts.size());
            row.put("avgAptitudeScore", Math.round(avgApt));
            row.put("codingCount", codeCount);
            row.put("interviewCount", interviewCount);
            row.put("adminTasksCompleted", adminDone);
            row.put("adminTasksTotal", activeAdminTasks);
            row.put("badgesCount", badgesCount);
            list.add(row);
        }
        return list;
    }
}

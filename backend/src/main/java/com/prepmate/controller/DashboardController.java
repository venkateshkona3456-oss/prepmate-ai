package com.prepmate.controller;

import com.prepmate.model.*;
import com.prepmate.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final UserRepository userRepo;
    private final AptitudeAttemptRepository aptitudeRepo;
    private final CodingSubmissionRepository codingRepo;
    private final MockInterviewRepository interviewRepo;
    private final ResumeAnalysisRepository resumeRepo;
    private final DailyTaskRepository taskRepo;
    private final AdminTaskRepository adminTaskRepo;
    private final StudentTaskCompletionRepository completionRepo;
    private final PlacementNotificationRepository notificationRepo;
    private final StudentAchievementRepository achievementRepo;

    public DashboardController(
            UserRepository userRepo,
            AptitudeAttemptRepository aptitudeRepo,
            CodingSubmissionRepository codingRepo,
            MockInterviewRepository interviewRepo,
            ResumeAnalysisRepository resumeRepo,
            DailyTaskRepository taskRepo,
            AdminTaskRepository adminTaskRepo,
            StudentTaskCompletionRepository completionRepo,
            PlacementNotificationRepository notificationRepo,
            StudentAchievementRepository achievementRepo
    ) {
        this.userRepo = userRepo;
        this.aptitudeRepo = aptitudeRepo;
        this.codingRepo = codingRepo;
        this.interviewRepo = interviewRepo;
        this.resumeRepo = resumeRepo;
        this.taskRepo = taskRepo;
        this.adminTaskRepo = adminTaskRepo;
        this.completionRepo = completionRepo;
        this.notificationRepo = notificationRepo;
        this.achievementRepo = achievementRepo;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "prepmate-backend");
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepo.findById(userId).orElseThrow();
        List<AptitudeAttempt> attempts = aptitudeRepo.findByUserIdOrderByAttemptedAtDesc(userId);
        List<CodingSubmission> submissions = codingRepo.findByUserIdOrderBySubmittedAtDesc(userId);
        List<MockInterview> interviews = interviewRepo.findByUserIdOrderByCreatedAtDesc(userId);
        List<ResumeAnalysis> resumes = resumeRepo.findByUserIdOrderByAnalyzedAtDesc(userId);
        List<DailyTask> personalTasks = taskRepo.findByUserIdOrderByCreatedAtDesc(userId);
        List<AdminTask> assignedTasks = adminTaskRepo.findByCompanyIdIsNullAndActiveTrueOrderByCreatedAtDesc();
        Set<Long> completedAdminIds = completionRepo.findByStudentId(userId).stream()
                .filter(c -> Boolean.TRUE.equals(c.getCompleted()))
                .map(StudentTaskCompletion::getAdminTaskId)
                .collect(Collectors.toSet());

        double avgAptitude = attempts.stream()
                .mapToDouble(a -> a.getScorePercent() != null ? a.getScorePercent() : 0.0)
                .average().orElse(0.0);
        int latestAts = (resumes.isEmpty() || resumes.get(0).getAtsScore() == null) ? 0 : resumes.get(0).getAtsScore();
        long personalDone = personalTasks.stream().filter(t -> Boolean.TRUE.equals(t.getCompleted())).count();
        long adminDone = assignedTasks.stream().filter(t -> completedAdminIds.contains(t.getId())).count();

        List<Map<String, Object>> assignedList = new ArrayList<>();
        for (AdminTask t : assignedTasks) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId());
            row.put("title", t.getTitle());
            row.put("description", t.getDescription());
            row.put("category", t.getCategory());
            row.put("frequency", t.getFrequency());
            row.put("estimatedMinutes", t.getEstimatedMinutes() != null ? t.getEstimatedMinutes() : 30);
            row.put("points", t.getPoints() != null ? t.getPoints() : 20);
            row.put("dueDate", t.getDueDate());
            row.put("completed", completedAdminIds.contains(t.getId()));
            assignedList.add(row);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("readinessScore", user.getReadinessScore() != null ? user.getReadinessScore() : 45);
        res.put("streakDays", user.getStreakDays() != null ? user.getStreakDays() : 1);
        res.put("points", user.getPoints() != null ? user.getPoints() : 0);
        res.put("targetRole", user.getTargetRole() != null ? user.getTargetRole() : "Software Engineer");
        res.put("codingSubmissions", submissions.size());
        res.put("completedTasks", personalDone + adminDone);
        res.put("totalTasks", personalTasks.size() + assignedTasks.size());
        res.put("adminTasksCompleted", adminDone);
        res.put("adminTasksTotal", assignedTasks.size());
        res.put("avgAptitudeScore", avgAptitude);
        res.put("mockInterviewsCount", interviews.size());
        res.put("latestAtsScore", latestAts);
        res.put("assignedTasks", assignedList);
        res.put("notifications", notificationRepo.findByActiveTrueOrderByPublishedAtDesc());
        res.put("achievements", achievementRepo.findByStudentIdOrderByEarnedAtDesc(userId));
        return res;
    }

    @GetMapping("/notifications")
    public List<PlacementNotification> getActiveNotifications() {
        return notificationRepo.findByActiveTrueOrderByPublishedAtDesc();
    }

    @GetMapping("/progress")
    public Map<String, Object> getProgress(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepo.findById(userId).orElseThrow();
        List<AptitudeAttempt> attempts = aptitudeRepo.findByUserIdOrderByAttemptedAtDesc(userId);
        List<CodingSubmission> submissions = codingRepo.findByUserIdOrderBySubmittedAtDesc(userId);
        List<MockInterview> interviews = interviewRepo.findByUserIdOrderByCreatedAtDesc(userId);
        List<ResumeAnalysis> resumes = resumeRepo.findByUserIdOrderByAnalyzedAtDesc(userId);

        double avgAptitude = attempts.stream()
                .mapToDouble(a -> a.getScorePercent() != null ? a.getScorePercent() : 0.0)
                .average().orElse(0.0);
        double avgCoding = submissions.stream()
                .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                .average().orElse(0.0);
        double avgInterview = interviews.stream()
                .filter(i -> i.getOverallScore() != null && i.getOverallScore() > 0)
                .mapToInt(MockInterview::getOverallScore)
                .average().orElse(0.0);
        int latestAts = (resumes.isEmpty() || resumes.get(0).getAtsScore() == null) ? 0 : resumes.get(0).getAtsScore();

        List<Map<String, String>> recent = new ArrayList<>();
        attempts.stream().limit(3).forEach(a -> recent.add(Map.of(
                "label", "Aptitude (" + a.getCategory() + ")",
                "score", Math.round(a.getScorePercent() != null ? a.getScorePercent() : 0.0) + "%"
        )));
        submissions.stream().limit(3).forEach(s -> recent.add(Map.of(
                "label", "Coding (" + s.getLanguage() + ")",
                "score", (s.getScore() != null ? s.getScore() : 0) + "/100"
        )));
        interviews.stream().limit(2).forEach(i -> recent.add(Map.of(
                "label", "Mock Interview (" + i.getCompany() + ")",
                "score", (i.getOverallScore() == null ? 0 : i.getOverallScore()) + "/100"
        )));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("readinessScore", user.getReadinessScore() != null ? user.getReadinessScore() : 45);
        res.put("points", user.getPoints() != null ? user.getPoints() : 0);
        res.put("streakDays", user.getStreakDays() != null ? user.getStreakDays() : 1);
        res.put("targetRole", user.getTargetRole() != null ? user.getTargetRole() : "Software Engineer");
        res.put("aptitudeAttemptsCount", attempts.size());
        res.put("codingSubmissionsCount", submissions.size());
        res.put("mockInterviewsCount", interviews.size());
        res.put("avgAptitudeScore", avgAptitude);
        res.put("avgCodingScore", avgCoding);
        res.put("avgInterviewScore", avgInterview);
        res.put("latestAtsScore", latestAts);
        res.put("recentAttempts", recent);
        res.put("achievements", achievementRepo.findByStudentIdOrderByEarnedAtDesc(userId));
        return res;
    }
}

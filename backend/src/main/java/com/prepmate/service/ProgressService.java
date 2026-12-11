package com.prepmate.service;

import com.prepmate.model.*;
import com.prepmate.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProgressService {

    private final UserRepository userRepo;
    private final AptitudeAttemptRepository aptitudeRepo;
    private final CodingSubmissionRepository codingRepo;
    private final MockInterviewRepository interviewRepo;
    private final ResumeAnalysisRepository resumeRepo;
    private final DailyTaskRepository taskRepo;
    private final AdminTaskRepository adminTaskRepo;
    private final StudentTaskCompletionRepository completionRepo;

    public ProgressService(
            UserRepository userRepo,
            AptitudeAttemptRepository aptitudeRepo,
            CodingSubmissionRepository codingRepo,
            MockInterviewRepository interviewRepo,
            ResumeAnalysisRepository resumeRepo,
            DailyTaskRepository taskRepo,
            AdminTaskRepository adminTaskRepo,
            StudentTaskCompletionRepository completionRepo
    ) {
        this.userRepo = userRepo;
        this.aptitudeRepo = aptitudeRepo;
        this.codingRepo = codingRepo;
        this.interviewRepo = interviewRepo;
        this.resumeRepo = resumeRepo;
        this.taskRepo = taskRepo;
        this.adminTaskRepo = adminTaskRepo;
        this.completionRepo = completionRepo;
    }

    public int recalculateReadiness(Long userId) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) {
            return 45;
        }

        List<AptitudeAttempt> attempts = aptitudeRepo.findByUserIdOrderByAttemptedAtDesc(userId);
        List<CodingSubmission> submissions = codingRepo.findByUserIdOrderBySubmittedAtDesc(userId);
        List<MockInterview> interviews = interviewRepo.findByUserIdOrderByCreatedAtDesc(userId);
        List<ResumeAnalysis> resumes = resumeRepo.findByUserIdOrderByAnalyzedAtDesc(userId);
        List<DailyTask> tasks = taskRepo.findByUserIdOrderByCreatedAtDesc(userId);
        long totalAdminTasks = adminTaskRepo.findByCompanyIdIsNullAndActiveTrueOrderByCreatedAtDesc().size();
        long completedAdminTasks = completionRepo.countByStudentIdAndCompletedTrue(userId);

        double aptAvg = attempts.stream()
                .mapToDouble(AptitudeAttempt::getScorePercent)
                .average()
                .orElse(0.0);

        double codeAvg = submissions.stream()
                .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                .average()
                .orElse(0.0);

        double interviewAvg = interviews.stream()
                .filter(i -> i.getOverallScore() != null && i.getOverallScore() > 0)
                .mapToInt(MockInterview::getOverallScore)
                .average()
                .orElse(0.0);

        int atsScore = resumes.isEmpty() || resumes.get(0).getAtsScore() == null
                ? 0
                : resumes.get(0).getAtsScore();

        long completedPersonal = tasks.stream().filter(t -> Boolean.TRUE.equals(t.getCompleted())).count();
        long totalTasks = tasks.size() + totalAdminTasks;
        long totalDone = completedPersonal + completedAdminTasks;
        double taskScore = totalTasks == 0 ? 0.0 : Math.min(100.0, (totalDone * 100.0) / totalTasks);

        double weighted = 20.0
                + (aptAvg * 0.22)
                + (codeAvg * 0.22)
                + (interviewAvg * 0.20)
                + (atsScore * 0.16)
                + ((taskScore / 100.0) * 5.0);

        int finalScore = (int) Math.max(20, Math.min(100, Math.round(weighted)));
        user.setReadinessScore(finalScore);
        userRepo.save(user);
        return finalScore;
    }
}

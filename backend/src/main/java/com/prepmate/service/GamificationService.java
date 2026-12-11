package com.prepmate.service;

import com.prepmate.model.*;
import com.prepmate.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class GamificationService {

    private final UserRepository userRepo;
    private final StudentAchievementRepository achievementRepo;
    private final AptitudeAttemptRepository aptitudeRepo;
    private final CodingSubmissionRepository codingRepo;
    private final MockInterviewRepository interviewRepo;
    private final ResumeAnalysisRepository resumeRepo;
    private final StudentTaskCompletionRepository adminCompletionRepo;
    private final DailyTaskRepository dailyTaskRepo;

    public GamificationService(
            UserRepository userRepo,
            StudentAchievementRepository achievementRepo,
            AptitudeAttemptRepository aptitudeRepo,
            CodingSubmissionRepository codingRepo,
            MockInterviewRepository interviewRepo,
            ResumeAnalysisRepository resumeRepo,
            StudentTaskCompletionRepository adminCompletionRepo,
            DailyTaskRepository dailyTaskRepo
    ) {
        this.userRepo = userRepo;
        this.achievementRepo = achievementRepo;
        this.aptitudeRepo = aptitudeRepo;
        this.codingRepo = codingRepo;
        this.interviewRepo = interviewRepo;
        this.resumeRepo = resumeRepo;
        this.adminCompletionRepo = adminCompletionRepo;
        this.dailyTaskRepo = dailyTaskRepo;
    }

    public User recordDailyActivity(Long userId, int pointsDelta) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null || "ADMIN".equalsIgnoreCase(user.getRole())) {
            return user;
        }

        LocalDate today = LocalDate.now();
        LocalDate last = user.getLastActiveDate();
        int currentStreak = user.getStreakDays() != null ? user.getStreakDays() : 0;

        if (last == null) {
            user.setStreakDays(Math.max(1, currentStreak));
        } else if (last.equals(today.minusDays(1))) {
            user.setStreakDays(currentStreak + 1);
        } else if (last.isBefore(today.minusDays(1))) {
            user.setStreakDays(1);
        }
        user.setLastActiveDate(today);

        int existingPoints = user.getPoints() != null ? user.getPoints() : 0;
        user.setPoints(Math.max(0, existingPoints + pointsDelta));
        User saved = userRepo.save(user);

        evaluateBadges(saved);
        return userRepo.findById(userId).orElse(saved);
    }

    public void evaluateBadges(User user) {
        Long userId = user.getId();
        List<AptitudeAttempt> attempts = aptitudeRepo.findByUserIdOrderByAttemptedAtDesc(userId);
        List<CodingSubmission> submissions = codingRepo.findByUserIdOrderBySubmittedAtDesc(userId);
        List<MockInterview> interviews = interviewRepo.findByUserIdOrderByCreatedAtDesc(userId);
        List<ResumeAnalysis> resumes = resumeRepo.findByUserIdOrderByAnalyzedAtDesc(userId);
        long adminTasksDone = adminCompletionRepo.countByStudentIdAndCompletedTrue(userId);
        long personalTasksDone = dailyTaskRepo.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(t -> Boolean.TRUE.equals(t.getCompleted())).count();

        if (!attempts.isEmpty() || !submissions.isEmpty() || adminTasksDone > 0 || personalTasksDone > 0) {
            award(user, "FIRST_STEP", "First Milestone", "Completed your first learning task or practice session.", 15);
        }
        if (attempts.stream().anyMatch(a -> a.getScorePercent() >= 80.0)) {
            award(user, "APTITUDE_ACE", "Aptitude Ace", "Scored 80%+ in an Aptitude practice test.", 30);
        }
        if (submissions.size() >= 3) {
            award(user, "CODE_WARRIOR", "Code Warrior", "Submitted 3 or more Java/Python/SQL coding solutions.", 40);
        }
        if (interviews.stream().anyMatch(i -> i.getOverallScore() != null && i.getOverallScore() > 0)) {
            award(user, "INTERVIEW_PRO", "Interview Ready", "Completed a full AI Mock Interview evaluation.", 35);
        }
        if (resumes.stream().anyMatch(r -> r.getAtsScore() != null && r.getAtsScore() >= 75)) {
            award(user, "ATS_READY", "ATS Optimizer", "Achieved a 75+ ATS Resume Score.", 25);
        }
        if ((user.getStreakDays() != null ? user.getStreakDays() : 0) >= 3) {
            award(user, "STREAK_3", "3-Day Streak", "Maintained 3 consecutive days of placement prep.", 30);
        }
        if ((user.getStreakDays() != null ? user.getStreakDays() : 0) >= 7) {
            award(user, "STREAK_7", "7-Day Consistency", "Maintained a full 7-day learning streak!", 60);
        }
        if ((user.getPoints() != null ? user.getPoints() : 0) >= 100) {
            award(user, "CENTURION", "100+ Points Club", "Earned 100 or more placement prep points.", 25);
        }
    }

    private void award(User user, String code, String title, String description, int bonus) {
        if (achievementRepo.existsByStudentIdAndBadgeCode(user.getId(), code)) {
            return;
        }
        StudentAchievement badge = new StudentAchievement();
        badge.setStudentId(user.getId());
        badge.setBadgeCode(code);
        badge.setBadgeTitle(title);
        badge.setDescription(description);
        badge.setPointsBonus(bonus);
        achievementRepo.save(badge);

        int current = user.getPoints() != null ? user.getPoints() : 0;
        user.setPoints(current + bonus);
        userRepo.save(user);
    }

    public List<StudentAchievement> getAchievements(Long studentId) {
        return achievementRepo.findByStudentIdOrderByEarnedAtDesc(studentId);
    }
}

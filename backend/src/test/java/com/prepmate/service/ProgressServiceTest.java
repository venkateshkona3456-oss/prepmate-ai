package com.prepmate.service;

import com.prepmate.model.*;
import com.prepmate.repository.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProgressServiceTest {

    @Test
    void calculatesAndPersistsReadinessScore() {
        UserRepository userRepo = mock(UserRepository.class);
        AptitudeAttemptRepository aptRepo = mock(AptitudeAttemptRepository.class);
        CodingSubmissionRepository codeRepo = mock(CodingSubmissionRepository.class);
        MockInterviewRepository interviewRepo = mock(MockInterviewRepository.class);
        ResumeAnalysisRepository resumeRepo = mock(ResumeAnalysisRepository.class);
        DailyTaskRepository taskRepo = mock(DailyTaskRepository.class);
        AdminTaskRepository adminTaskRepo = mock(AdminTaskRepository.class);
        StudentTaskCompletionRepository completionRepo = mock(StudentTaskCompletionRepository.class);

        User user = new User();
        user.setId(1L);
        user.setReadinessScore(45);

        AptitudeAttempt apt = new AptitudeAttempt();
        apt.setScorePercent(80.0);

        CodingSubmission sub = new CodingSubmission();
        sub.setScore(90);

        MockInterview interview = new MockInterview();
        interview.setOverallScore(85);

        ResumeAnalysis resume = new ResumeAnalysis();
        resume.setAtsScore(75);

        DailyTask task = new DailyTask();
        task.setCompleted(true);

        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(aptRepo.findByUserIdOrderByAttemptedAtDesc(1L)).thenReturn(List.of(apt));
        when(codeRepo.findByUserIdOrderBySubmittedAtDesc(1L)).thenReturn(List.of(sub));
        when(interviewRepo.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(interview));
        when(resumeRepo.findByUserIdOrderByAnalyzedAtDesc(1L)).thenReturn(List.of(resume));
        when(taskRepo.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(task));
        when(adminTaskRepo.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of());
        when(completionRepo.countByStudentIdAndCompletedTrue(1L)).thenReturn(0L);
        when(userRepo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService service = new ProgressService(
                userRepo, aptRepo, codeRepo, interviewRepo, resumeRepo, taskRepo, adminTaskRepo, completionRepo
        );

        int score = service.recalculateReadiness(1L);
        assertEquals(91, score);
        assertTrue(user.getReadinessScore() >= 90);
        verify(userRepo).save(user);
    }
}

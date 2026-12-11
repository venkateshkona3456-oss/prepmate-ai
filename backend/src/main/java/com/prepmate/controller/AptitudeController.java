package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.AptitudeAttemptRequest;
import com.prepmate.model.AptitudeAttempt;
import com.prepmate.model.AptitudeQuestion;
import com.prepmate.repository.AptitudeAttemptRepository;
import com.prepmate.repository.AptitudeQuestionRepository;
import com.prepmate.service.GamificationService;
import com.prepmate.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aptitude")
public class AptitudeController {

    private final AptitudeQuestionRepository questionRepo;
    private final AptitudeAttemptRepository attemptRepo;
    private final ProgressService progressService;
    private final GamificationService gamificationService;

    public AptitudeController(
            AptitudeQuestionRepository questionRepo,
            AptitudeAttemptRepository attemptRepo,
            ProgressService progressService,
            GamificationService gamificationService
    ) {
        this.questionRepo = questionRepo;
        this.attemptRepo = attemptRepo;
        this.progressService = progressService;
        this.gamificationService = gamificationService;
    }

    @GetMapping("/questions")
    public List<AptitudeQuestion> getQuestions(@RequestParam(required = false) String category) {
        if (category == null || category.isBlank() || category.equalsIgnoreCase("ALL")) {
            return questionRepo.findAll();
        }
        return questionRepo.findByCategory(category.toUpperCase());
    }

    @PostMapping("/attempt")
    public AptitudeAttempt submitAttempt(Authentication auth, @Valid @RequestBody AptitudeAttemptRequest req) {
        Long userId = (Long) auth.getPrincipal();
        if (req.correctAnswers() > req.totalQuestions()) {
            throw new IllegalArgumentException("Correct answers cannot exceed total questions.");
        }
        AptitudeAttempt attempt = new AptitudeAttempt();
        attempt.setUserId(userId);
        attempt.setCategory(req.category().toUpperCase());
        attempt.setTotalQuestions(req.totalQuestions());
        attempt.setCorrectAnswers(req.correctAnswers());
        attempt.setScorePercent(req.scorePercent());
        AptitudeAttempt saved = attemptRepo.save(attempt);
        int pts = req.scorePercent() >= 80.0 ? 30 : 20;
        gamificationService.recordDailyActivity(userId, pts);
        progressService.recalculateReadiness(userId);
        return saved;
    }

    @GetMapping("/history")
    public List<AptitudeAttempt> getHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return attemptRepo.findByUserIdOrderByAttemptedAtDesc(userId);
    }
}

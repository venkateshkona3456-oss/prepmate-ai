package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.CodingSubmitRequest;
import com.prepmate.model.CodingProblem;
import com.prepmate.model.CodingSubmission;
import com.prepmate.repository.CodingProblemRepository;
import com.prepmate.repository.CodingSubmissionRepository;
import com.prepmate.service.GamificationService;
import com.prepmate.service.GeminiService;
import com.prepmate.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coding")
public class CodingController {

    private final CodingProblemRepository problemRepo;
    private final CodingSubmissionRepository submissionRepo;
    private final GeminiService geminiService;
    private final ProgressService progressService;
    private final GamificationService gamificationService;

    public CodingController(
            CodingProblemRepository problemRepo,
            CodingSubmissionRepository submissionRepo,
            GeminiService geminiService,
            ProgressService progressService,
            GamificationService gamificationService
    ) {
        this.problemRepo = problemRepo;
        this.submissionRepo = submissionRepo;
        this.geminiService = geminiService;
        this.progressService = progressService;
        this.gamificationService = gamificationService;
    }

    @GetMapping("/problems")
    public List<CodingProblem> getProblems(@RequestParam(required = false) String language) {
        if (language == null || language.isBlank() || language.equalsIgnoreCase("ALL")) {
            return problemRepo.findAll();
        }
        return problemRepo.findByLanguage(language.toUpperCase());
    }

    @GetMapping("/submissions")
    public List<CodingSubmission> getSubmissions(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return submissionRepo.findByUserIdOrderBySubmittedAtDesc(userId);
    }

    @PostMapping("/submit")
    public CodingSubmission submitCode(Authentication auth, @Valid @RequestBody CodingSubmitRequest req) {
        Long userId = (Long) auth.getPrincipal();
        CodingProblem problem = problemRepo.findById(req.problemId()).orElseThrow();
        String language = req.language().toUpperCase();

        String prompt = String.format(
                "You are a senior placement technical interviewer. Review this %s solution for '%s'.\n"
                        + "Problem: %s\nSample Input: %s\nSample Output: %s\n\nStudent Code:\n%s\n\n"
                        + "Provide:\n1. Correctness & Edge Cases\n2. Time & Space Complexity\n3. Suggested Improvements\n"
                        + "4. End with 'SCORE: <number 0-100>'.",
                language, problem.getTitle(), problem.getDescription(),
                problem.getSampleInput(), problem.getSampleOutput(), req.submittedCode()
        );

        String aiFeedback = geminiService.generateText(prompt);
        int score = extractScore(aiFeedback, 75);

        CodingSubmission submission = new CodingSubmission();
        submission.setUserId(userId);
        submission.setProblemId(req.problemId());
        submission.setLanguage(language);
        submission.setSubmittedCode(req.submittedCode());
        submission.setAiFeedback(aiFeedback);
        submission.setScore(score);
        submission.setStatus("REVIEWED");
        CodingSubmission saved = submissionRepo.save(submission);
        gamificationService.recordDailyActivity(userId, 30);
        progressService.recalculateReadiness(userId);
        return saved;
    }

    private int extractScore(String text, int fallback) {
        try {
            int idx = text.lastIndexOf("SCORE:");
            if (idx >= 0) {
                String tail = text.substring(idx + 6).replaceAll("[^0-9]", " ").trim().split("\\s+")[0];
                int val = Integer.parseInt(tail);
                return Math.max(0, Math.min(100, val));
            }
        } catch (Exception ignored) {}
        return fallback;
    }
}

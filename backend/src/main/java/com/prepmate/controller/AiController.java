package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.CareerGuidanceRequest;
import com.prepmate.dto.RequestDtos.InterviewReplyRequest;
import com.prepmate.dto.RequestDtos.InterviewStartRequest;
import com.prepmate.dto.RequestDtos.ResumeAnalyzeRequest;
import com.prepmate.model.CareerGuidanceLog;
import com.prepmate.model.MockInterview;
import com.prepmate.model.ResumeAnalysis;
import com.prepmate.repository.CareerGuidanceLogRepository;
import com.prepmate.repository.MockInterviewRepository;
import com.prepmate.repository.ResumeAnalysisRepository;
import com.prepmate.service.GamificationService;
import com.prepmate.service.GeminiService;
import com.prepmate.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final GeminiService geminiService;
    private final MockInterviewRepository interviewRepo;
    private final ResumeAnalysisRepository resumeRepo;
    private final CareerGuidanceLogRepository careerRepo;
    private final ProgressService progressService;
    private final GamificationService gamificationService;

    public AiController(
            GeminiService geminiService,
            MockInterviewRepository interviewRepo,
            ResumeAnalysisRepository resumeRepo,
            CareerGuidanceLogRepository careerRepo,
            ProgressService progressService,
            GamificationService gamificationService
    ) {
        this.geminiService = geminiService;
        this.interviewRepo = interviewRepo;
        this.resumeRepo = resumeRepo;
        this.careerRepo = careerRepo;
        this.progressService = progressService;
        this.gamificationService = gamificationService;
    }

    @PostMapping("/interview/start")
    public Map<String, Object> startInterview(Authentication auth, @Valid @RequestBody InterviewStartRequest req) {
        Long userId = (Long) auth.getPrincipal();
        String company = req.company().trim();
        String type = req.interviewType().trim();
        String role = req.roleTitle().trim();

        String prompt = String.format(
                "You are an interviewer at %s conducting a %s interview for the %s role. "
                        + "Greet the candidate briefly and ask the first realistic interview question.",
                company, type, role
        );
        String question = geminiService.generateText(prompt);

        MockInterview session = new MockInterview();
        session.setUserId(userId);
        session.setCompany(company);
        session.setInterviewType(type);
        session.setRoleTitle(role);
        session.setTranscript("Interviewer: " + question);
        MockInterview saved = interviewRepo.save(session);

        return Map.of("sessionId", saved.getId(), "question", question);
    }

    @PostMapping("/interview/reply")
    public Map<String, Object> replyInterview(Authentication auth, @Valid @RequestBody InterviewReplyRequest req) {
        Long userId = (Long) auth.getPrincipal();
        if (!req.finish() && (req.answer() == null || req.answer().isBlank())) {
            throw new IllegalArgumentException("Please enter an answer before sending.");
        }

        MockInterview session = interviewRepo.findById(req.sessionId())
                .filter(s -> s.getUserId().equals(userId))
                .orElseThrow();

        String answerText = req.answer() != null ? req.answer().trim() : "[Finished]";
        String updatedTranscript = session.getTranscript() + "\nCandidate: " + answerText;

        if (req.finish()) {
            String evalPrompt = "Evaluate this campus placement mock interview transcript for "
                    + session.getCompany() + " (" + session.getRoleTitle() + ").\n\n"
                    + updatedTranscript + "\n\nProvide strengths, areas for improvement, and end with 'SCORE: <0-100>'.";
            String evaluation = geminiService.generateText(evalPrompt);
            int score = extractScore(evaluation, 76);

            session.setTranscript(updatedTranscript);
            session.setAiEvaluation(evaluation);
            session.setOverallScore(score);
            interviewRepo.save(session);
            gamificationService.recordDailyActivity(userId, 25);
            progressService.recalculateReadiness(userId);

            return Map.of("evaluation", evaluation, "overallScore", score);
        } else {
            String nextPrompt = "Continue this " + session.getCompany() + " " + session.getInterviewType()
                    + " interview. Give brief constructive feedback on the candidate's last answer, then ask the next question.\n\n"
                    + updatedTranscript;
            String reply = geminiService.generateText(nextPrompt);

            session.setTranscript(updatedTranscript + "\nInterviewer: " + reply);
            interviewRepo.save(session);

            return Map.of("reply", reply);
        }
    }

    @GetMapping("/interview/history")
    public List<MockInterview> interviewHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return interviewRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/resume/analyze")
    public ResumeAnalysis analyzeResume(Authentication auth, @Valid @RequestBody ResumeAnalyzeRequest req) {
        Long userId = (Long) auth.getPrincipal();
        String targetRole = req.targetRole().trim();
        String resumeText = req.resumeText().trim();

        String prompt = "Analyze this student resume for the target role '" + targetRole + "'.\n"
                + "Return sections clearly labeled:\n"
                + "STRENGTHS:\n<bullet points>\n\n"
                + "MISSING_SKILLS:\n<bullet points>\n\n"
                + "RECOMMENDATIONS:\n<bullet points>\n\n"
                + "SCORE: <0-100>\n\nResume:\n" + resumeText;

        String aiText = geminiService.generateText(prompt);
        int atsScore = extractScore(aiText, 72);

        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setUserId(userId);
        analysis.setTargetRole(targetRole);
        analysis.setResumeText(resumeText);
        analysis.setAtsScore(atsScore);
        analysis.setStrengths(extractSection(aiText, "STRENGTHS:", "MISSING_SKILLS:", aiText));
        analysis.setMissingSkills(extractSection(aiText, "MISSING_SKILLS:", "RECOMMENDATIONS:", "Review role keywords."));
        analysis.setRecommendations(extractSection(aiText, "RECOMMENDATIONS:", "SCORE:", "Quantify project impact."));
        ResumeAnalysis saved = resumeRepo.save(analysis);
        gamificationService.recordDailyActivity(userId, 15);
        progressService.recalculateReadiness(userId);
        return saved;
    }

    @GetMapping("/resume/history")
    public List<ResumeAnalysis> resumeHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return resumeRepo.findByUserIdOrderByAnalyzedAtDesc(userId);
    }

    @PostMapping("/career-guidance")
    public CareerGuidanceLog askCareerGuidance(Authentication auth, @Valid @RequestBody CareerGuidanceRequest req) {
        Long userId = (Long) auth.getPrincipal();
        String query = req.query().trim();

        String prompt = "You are PrepMate AI Career Mentor helping a college student prepare for campus placements "
                + "(TCS, Infosys, Accenture, and product companies). Answer concisely and practically:\n\n" + query;

        String aiResponse = geminiService.generateText(prompt);

        CareerGuidanceLog log = new CareerGuidanceLog();
        log.setUserId(userId);
        log.setUserQuery(query);
        log.setAiResponse(aiResponse);
        return careerRepo.save(log);
    }

    @GetMapping("/career-guidance/history")
    public List<CareerGuidanceLog> careerHistory(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return careerRepo.findByUserIdOrderByCreatedAtAsc(userId);
    }

    private int extractScore(String text, int fallback) {
        try {
            int idx = text.lastIndexOf("SCORE:");
            if (idx >= 0) {
                String tail = text.substring(idx + 6).replaceAll("[^0-9]", " ").trim().split("\\s+")[0];
                return Math.max(0, Math.min(100, Integer.parseInt(tail)));
            }
        } catch (Exception ignored) {}
        return fallback;
    }

    private String extractSection(String text, String startMarker, String endMarker, String fallback) {
        int start = text.indexOf(startMarker);
        if (start < 0) return fallback;
        int from = start + startMarker.length();
        int end = text.indexOf(endMarker, from);
        if (end < 0) return text.substring(from).trim();
        return text.substring(from, end).trim();
    }
}

package com.prepmate;

import com.prepmate.model.AptitudeQuestion;
import com.prepmate.model.CompanyPrepModule;
import com.prepmate.model.CompanyQuestion;
import com.prepmate.repository.AptitudeQuestionRepository;
import com.prepmate.repository.CompanyPrepModuleRepository;
import com.prepmate.repository.CompanyQuestionRepository;
import com.prepmate.service.GeminiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class PlacementFeaturesIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CompanyPrepModuleRepository companyRepo;

    @Autowired
    private CompanyQuestionRepository companyQuestionRepo;

    @Autowired
    private AptitudeQuestionRepository aptitudeQuestionRepo;

    @MockitoBean
    private GeminiService geminiService;

    @Test
    void allSixNewPlacementFeaturesWorkEndToEnd() throws Exception {
        when(geminiService.generateText(anyString()))
                .thenReturn("Well structured answer with strong clarity and technical depth. SCORE: 85");

        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Register fresh student
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Feature Tester\",\"email\":\"features6@college.edu\",\"password\":\"pass1234\",\"branch\":\"Computer Science\",\"graduationYear\":2026}"))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).path("token").asString();

        // 1. Eligibility Checker
        mockMvc.perform(post("/api/features/eligibility/check")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cgpa\":8.2,\"activeBacklogs\":0,\"branch\":\"Computer Science\",\"graduationYear\":2026,\"category\":\"ALL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalChecked").isNumber())
                .andExpect(jsonPath("$.summary.eligibleCount").isNumber());

        // 2. Adaptive Aptitude Tests (3-question flow + difficulty adaptation)
        MvcResult adaptStart = mockMvc.perform(post("/api/features/adaptive-aptitude/start")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"ALL\",\"questionCount\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.session.id").exists())
                .andExpect(jsonPath("$.question.id").exists())
                .andReturn();

        JsonNode adaptNode = objectMapper.readTree(adaptStart.getResponse().getContentAsString());
        long adaptSessionId = adaptNode.path("session").path("id").asLong();
        long currentQId = adaptNode.path("question").path("id").asLong();

        for (int step = 0; step < 3; step++) {
            AptitudeQuestion dbQ = aptitudeQuestionRepo.findById(currentQId).orElseThrow();
            // Answer wrong on step 1 to trigger adaptive step-down, correct on step 0 and 2
            String opt = (step == 1)
                    ? ("A".equalsIgnoreCase(dbQ.getCorrectOption()) ? "B" : "A")
                    : dbQ.getCorrectOption();

            MvcResult ansRes = mockMvc.perform(post("/api/features/adaptive-aptitude/answer")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"sessionId\":" + adaptSessionId + ",\"questionId\":" + currentQId + ",\"selectedOption\":\"" + opt + "\"}"))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode ansNode = objectMapper.readTree(ansRes.getResponse().getContentAsString());
            if (!ansNode.path("completed").asBoolean()) {
                currentQId = ansNode.path("nextQuestion").path("id").asLong();
            }
        }

        mockMvc.perform(get("/api/features/adaptive-aptitude/history")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("COMPLETED"));

        // 3. Full Placement Drive Simulator (4 stages -> Offer Verdict)
        CompanyPrepModule firstComp = companyRepo.findAll().stream().findFirst().orElseThrow();
        MvcResult driveStart = mockMvc.perform(post("/api/features/drive/start")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyId\":" + firstComp.getId() + ",\"companyName\":\"" + firstComp.getCompanyName() + "\",\"roleTitle\":\"Java Developer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.drive.currentStage").value("APTITUDE"))
                .andReturn();

        long driveId = objectMapper.readTree(driveStart.getResponse().getContentAsString()).path("drive").path("id").asLong();

        mockMvc.perform(post("/api/features/drive/aptitude")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":" + driveId + ",\"totalQuestions\":5,\"correctAnswers\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStage").value("CODING"))
                .andExpect(jsonPath("$.aptitudeScore").value(80));

        mockMvc.perform(post("/api/features/drive/coding")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":" + driveId + ",\"language\":\"JAVA\",\"code\":\"class Solution { public int solve() { return 1; } }\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.drive.currentStage").value("TECHNICAL"))
                .andExpect(jsonPath("$.drive.codingScore").value(85));

        mockMvc.perform(post("/api/features/drive/technical")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":" + driveId + ",\"answer\":\"We use a HashMap and indexes to keep lookup O(1).\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.drive.currentStage").value("HR"))
                .andExpect(jsonPath("$.drive.technicalScore").value(85));

        mockMvc.perform(post("/api/features/drive/hr")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":" + driveId + ",\"answer\":\"I enjoy collaborating across teams and learning backend engineering.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStage").value("COMPLETED"))
                .andExpect(jsonPath("$.verdict").value("OFFER_READY"));

        // 4. Project Explanation Simulator
        MvcResult projStart = mockMvc.perform(post("/api/features/project/start")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectTitle\":\"Smart Resume Scorer\",\"techStack\":\"React, Spring Boot, MySQL\",\"projectDescription\":\"Parses PDF resumes and computes ATS keyword overlap scores using Gemini.\",\"targetRole\":\"Backend Developer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").exists())
                .andReturn();
        long projId = objectMapper.readTree(projStart.getResponse().getContentAsString()).path("sessionId").asLong();

        mockMvc.perform(post("/api/features/project/reply")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":" + projId + ",\"answer\":\"We store normalized tokens in indexed MySQL tables.\",\"finish\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore").value(85))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // 5. Group Discussion Simulator
        MvcResult gdStart = mockMvc.perform(post("/api/features/gd/start")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topic\":\"AI Assistants in Technical Education\",\"stance\":\"BALANCED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").exists())
                .andReturn();
        long gdId = objectMapper.readTree(gdStart.getResponse().getContentAsString()).path("sessionId").asLong();

        mockMvc.perform(post("/api/features/gd/reply")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":" + gdId + ",\"contribution\":\"AI speeds up feedback cycles when paired with verified core fundamentals.\",\"finish\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore").value(85))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // 6. Interview Revision Mode (save a company question, view overview, mark revised)
        CompanyQuestion cq = companyQuestionRepo.findAll().stream().findFirst().orElse(null);
        if (cq != null) {
            mockMvc.perform(post("/api/companies/questions/" + cq.getId() + "/save")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/api/features/revision/overview")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.savedCount").value(1));

            mockMvc.perform(post("/api/features/revision/mark/" + cq.getId())
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.practiced").value(true));
        } else {
            mockMvc.perform(get("/api/features/revision/overview")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.weakTopicsCount").isNumber());
        }
    }
}

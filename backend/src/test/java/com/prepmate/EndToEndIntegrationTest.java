package com.prepmate;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class EndToEndIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GeminiService geminiService;

    @Test
    void fullPlacementPreparationFlowWorksEndToEnd() throws Exception {
        when(geminiService.generateText(anyString()))
                .thenReturn("1. Correctness: Valid HashMap approach.\n2. Complexity: O(n) time.\nSCORE: 88");

        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // 1. Register student with custom target role ("Other" flow) and receive JWT
        String registerJson = """
                {
                  "fullName": "Priya Verma",
                  "email": "priya.verma@college.edu",
                  "password": "password123",
                  "college": "NIT Surathkal",
                  "branch": "CSE",
                  "graduationYear": 2026,
                  "targetRole": "Embedded Systems Engineer"
                }
                """;

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.email").value("priya.verma@college.edu"))
                .andExpect(jsonPath("$.user.targetRole").value("Embedded Systems Engineer"))
                .andReturn();

        JsonNode regNode = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String token = regNode.path("token").asString();

        // 1b. Student updates target role to a popular dropdown role
        mockMvc.perform(patch("/api/auth/target-role")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetRole\":\"AI/ML Engineer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetRole").value("AI/ML Engineer"));

        // 1c. Verify student login returns updated role
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"priya.verma@college.edu\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.targetRole").value("AI/ML Engineer"));

        // 2. Verify unauthenticated or invalid-token access returns 401 Unauthorized, while health checks are public
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer invalid.expired.token"))
                .andExpect(status().isUnauthorized());

        // 3. Fetch seeded Aptitude questions & submit attempt
        mockMvc.perform(get("/api/aptitude/questions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].questionText").exists());

        mockMvc.perform(post("/api/aptitude/attempt")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"QUANTITATIVE\",\"totalQuestions\":4,\"correctAnswers\":3,\"scorePercent\":75}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scorePercent").value(75.0));

        // 4. Fetch seeded Coding problems & submit Java code
        MvcResult probRes = mockMvc.perform(get("/api/coding/problems?language=JAVA")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").exists())
                .andReturn();
        long problemId = objectMapper.readTree(probRes.getResponse().getContentAsString()).get(0).path("id").asLong();

        mockMvc.perform(post("/api/coding/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"problemId\":" + problemId + ",\"language\":\"JAVA\",\"submittedCode\":\"class Solution { int[] twoSum(int[] a, int t){ return new int[]{0,1}; } }\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVIEWED"))
                .andExpect(jsonPath("$.score").value(88));

        // 4b. When GeminiService fails (e.g. missing API key), backend returns 503 with real error (never fake score)
        when(geminiService.generateText(anyString()))
                .thenThrow(new IllegalStateException("GEMINI_API_KEY is not configured on the backend server."));
        mockMvc.perform(post("/api/coding/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"problemId\":" + problemId + ",\"language\":\"JAVA\",\"submittedCode\":\"class Solution { int[] twoSum(int[] a, int t){ return new int[]{0,1}; } }\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("GEMINI_API_KEY is not configured on the backend server."));

        // 5. Fetch Company Prep modules (TCS, Infosys, Accenture)
        mockMvc.perform(get("/api/companies")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // 6. Create & toggle Daily Task
        MvcResult taskRes = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Revise SQL Joins\",\"category\":\"SQL\",\"estimatedMinutes\":25}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(false))
                .andReturn();
        long taskId = objectMapper.readTree(taskRes.getResponse().getContentAsString()).path("id").asLong();

        mockMvc.perform(patch("/api/tasks/" + taskId + "/toggle")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        // 7. Check Dashboard & Progress Tracking show updated targetRole
        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codingSubmissions").value(1))
                .andExpect(jsonPath("$.targetRole").value("AI/ML Engineer"));

        mockMvc.perform(get("/api/progress")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aptitudeAttemptsCount").value(1))
                .andExpect(jsonPath("$.targetRole").value("AI/ML Engineer"));
    }
}

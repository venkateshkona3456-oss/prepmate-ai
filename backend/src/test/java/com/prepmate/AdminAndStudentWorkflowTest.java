package com.prepmate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class AdminAndStudentWorkflowTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void adminAndStudentRoleWorkflowsAndTaskIsolationWork() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // 1. Seeded Admin logs in
        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@prepmate.ai\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andReturn();
        String adminToken = objectMapper.readTree(adminLogin.getResponse().getContentAsString())
                .path("token").asString();

        // 2. Register Student A and Student B
        MvcResult stuARes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Student One\",\"email\":\"s1@college.edu\",\"password\":\"pass1234\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("STUDENT"))
                .andReturn();
        String stuAToken = objectMapper.readTree(stuARes.getResponse().getContentAsString())
                .path("token").asString();

        MvcResult stuBRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Student Two\",\"email\":\"s2@college.edu\",\"password\":\"pass1234\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String stuBToken = objectMapper.readTree(stuBRes.getResponse().getContentAsString())
                .path("token").asString();

        // 3. Student CANNOT access Admin endpoints -> 403 Forbidden
        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/companies")
                        .header("Authorization", "Bearer " + stuAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"WIPRO\",\"trackName\":\"Wipro NLTH\",\"examPattern\":\"Quant+Code\",\"keyTopics\":\"Arrays\",\"sampleQuestions\":\"Reverse string\",\"tips\":\"Practice\"}"))
                .andExpect(status().isForbidden());

        // 4. Admin creates & updates a Company, Aptitude Question, Coding Problem, Task, and Notification
        MvcResult compRes = mockMvc.perform(post("/api/admin/companies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"WIPRO\",\"trackName\":\"Wipro NLTH\",\"examPattern\":\"Quant+Code\",\"keyTopics\":\"Arrays\",\"sampleQuestions\":\"Reverse string\",\"tips\":\"Practice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("WIPRO"))
                .andReturn();
        long companyId = objectMapper.readTree(compRes.getResponse().getContentAsString()).path("id").asLong();

        MvcResult aptRes = mockMvc.perform(post("/api/admin/aptitude")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"QUANTITATIVE\",\"topic\":\"Ratio\",\"difficulty\":\"EASY\",\"questionText\":\"2:3 equals ?\",\"optionA\":\"4:6\",\"optionB\":\"3:2\",\"optionC\":\"1:2\",\"optionD\":\"5:6\",\"correctOption\":\"A\",\"explanation\":\"Multiply by 2\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long aptId = objectMapper.readTree(aptRes.getResponse().getContentAsString()).path("id").asLong();

        MvcResult codeRes = mockMvc.perform(post("/api/admin/coding")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Reverse String\",\"language\":\"PYTHON\",\"difficulty\":\"EASY\",\"topic\":\"Strings\",\"description\":\"Reverse s\",\"sampleInput\":\"abc\",\"sampleOutput\":\"cba\",\"starterCode\":\"def rev(s): pass\",\"solutionHint\":\"s[::-1]\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long codeId = objectMapper.readTree(codeRes.getResponse().getContentAsString()).path("id").asLong();

        MvcResult taskRes = mockMvc.perform(post("/api/admin/tasks")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Admin Assigned SQL Drill\",\"description\":\"Complete 2 SQL queries\",\"category\":\"SQL\",\"frequency\":\"DAILY\",\"estimatedMinutes\":25,\"points\":35}"))
                .andExpect(status().isCreated())
                .andReturn();
        long adminTaskId = objectMapper.readTree(taskRes.getResponse().getContentAsString()).path("id").asLong();

        MvcResult notifRes = mockMvc.perform(post("/api/admin/notifications")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Wipro Campus Drive\",\"company\":\"WIPRO\",\"message\":\"Apply by Friday\",\"priority\":\"URGENT\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long notifId = objectMapper.readTree(notifRes.getResponse().getContentAsString()).path("id").asLong();

        // 5. Student A sees Admin-created company, task, and notification automatically
        mockMvc.perform(get("/api/companies?company=WIPRO")
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].companyName").value("WIPRO"));

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Wipro Campus Drive"));

        // 6. Student A completes the Admin task -> earns points + badge, while Student B remains incomplete!
        mockMvc.perform(patch("/api/tasks/assigned/" + adminTaskId + "/toggle")
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.points").value(60))
                .andExpect(jsonPath("$.achievements[0].badgeCode").value("FIRST_STEP"));

        MvcResult stuBDash = mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + stuBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adminTasksCompleted").value(0))
                .andExpect(jsonPath("$.points").value(10))
                .andReturn();

        JsonNode stuBDashJson = objectMapper.readTree(stuBDash.getResponse().getContentAsString());
        assert !stuBDashJson.path("assignedTasks").get(0).path("completed").asBoolean();

        // 7. Admin verifies overview, student report, and DELETE operations
        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTaskCompletions").value(1));

        mockMvc.perform(get("/api/admin/students")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").exists());

        // 7b. Verify upgraded Company Prep: roadmap, rounds, Java/Python/SQL solutions, and company Daily/Weekly Admin tasks
        mockMvc.perform(put("/api/admin/companies/" + companyId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"WIPRO\",\"category\":\"SERVICE_BASED\",\"trackName\":\"Wipro NLTH\",\"examPattern\":\"Quant+Code\",\"keyTopics\":\"Arrays\",\"sampleQuestions\":\"Reverse string\",\"tips\":\"Practice\",\"interviewRoundsDetailed\":\"Round 1: Online Assessment\\nRound 2: Technical + HR\",\"preparationRoadmap\":\"Week 1: Aptitude\\nWeek 2: Java/Python/SQL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preparationRoadmap").exists());

        MvcResult compQRes = mockMvc.perform(post("/api/admin/companies/" + companyId + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionType\":\"CODING\",\"difficulty\":\"EASY\",\"questionText\":\"Two Sum Check\",\"answerText\":\"Use a HashMap in O(n)\",\"explanation\":\"Store seen values\",\"javaSolution\":\"class Solution { }\",\"pythonSolution\":\"def two_sum(): pass\",\"sqlSolution\":\"SELECT 1;\",\"sourceType\":\"ADMIN_ADDED\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.javaSolution").value("class Solution { }"))
                .andReturn();
        long compQId = objectMapper.readTree(compQRes.getResponse().getContentAsString()).path("id").asLong();

        mockMvc.perform(post("/api/admin/tasks")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Wipro Weekly SQL Sprint\",\"description\":\"Finish SQL joins\",\"category\":\"SQL\",\"frequency\":\"WEEKLY\",\"estimatedMinutes\":45,\"points\":25,\"companyId\":" + companyId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyId").value(companyId));

        mockMvc.perform(get("/api/admin/companies/" + companyId + "/tasks")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].frequency").value("WEEKLY"));

        mockMvc.perform(get("/api/companies/" + companyId)
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company.interviewRoundsDetailed").exists())
                .andExpect(jsonPath("$.questions[0].pythonSolution").value("def two_sum(): pass"))
                .andExpect(jsonPath("$.questions[0].sqlSolution").value("SELECT 1;"))
                .andExpect(jsonPath("$.adminTasks[0].title").value("Wipro Weekly SQL Sprint"));

        mockMvc.perform(post("/api/companies/questions/" + compQId + "/save")
                        .header("Authorization", "Bearer " + stuAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(true));

        mockMvc.perform(post("/api/companies/" + companyId + "/tasks")
                        .header("Authorization", "Bearer " + stuAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Revise Wipro coding patterns\",\"frequency\":\"WEEKLY\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.frequency").value("WEEKLY"));

        mockMvc.perform(delete("/api/admin/companies/" + companyId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/admin/aptitude/" + aptId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/admin/coding/" + codeId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/admin/tasks/" + adminTaskId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/admin/notifications/" + notifId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }
}

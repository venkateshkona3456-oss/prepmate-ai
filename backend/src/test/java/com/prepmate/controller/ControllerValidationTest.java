package com.prepmate.controller;

import com.prepmate.repository.DailyTaskRepository;
import com.prepmate.repository.UserRepository;
import com.prepmate.security.JwtService;
import com.prepmate.service.GamificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ControllerValidationTest {

    private MockMvc mockMvc;
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        userRepository = mock(UserRepository.class);
        DailyTaskRepository taskRepository = mock(DailyTaskRepository.class);
        JwtService jwtService = new JwtService(
                "PrepMateAITestSecretKeyForJWTSigningMustBeAtLeast32BytesLong!",
                60_000
        );
        AuthController controller = new AuthController(
                userRepository, taskRepository, new BCryptPasswordEncoder(), jwtService, mock(GamificationService.class)
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void rejectsInvalidRegistrationEmailAndShortPassword() throws Exception {
        String body = """
                {
                  "fullName": "Aarav",
                  "email": "not-an-email",
                  "password": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void returnsUnauthorizedForWrongCredentials() throws Exception {
        when(userRepository.findByEmail("student@college.edu")).thenReturn(Optional.empty());

        String body = """
                {
                  "email": "student@college.edu",
                  "password": "wrongpassword"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }
}

package com.prepmate.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "PrepMateAITestSecretKeyForJWTSigningMustBeAtLeast32BytesLong!";

    @Test
    void generatesAndValidatesTokenWithRole() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60_000);
        String token = jwtService.generateToken(42L, "admin@prepmate.ai", "ADMIN");

        assertNotNull(token);
        assertTrue(jwtService.isValid(token));
        assertEquals(42L, jwtService.extractUserId(token));
        assertEquals("ADMIN", jwtService.extractRole(token));
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60_000);
        String token = jwtService.generateToken(1L, "student@college.edu");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertFalse(jwtService.isValid(tampered));
    }
}

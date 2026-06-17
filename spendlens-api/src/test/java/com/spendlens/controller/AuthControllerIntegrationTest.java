package com.spendlens.controller;

import com.spendlens.domain.User;
import com.spendlens.repository.UserRepository;
import com.spendlens.security.JwtService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for GET /api/v1/auth/me.
 * AC-3: valid cookie → 200 + user data. No cookie or expired → 401 + error envelope.
 *
 * Requires a running PostgreSQL test database (see application-test.yml / CI postgres service).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        testUser = new User();
        testUser.setGoogleId("google-123");
        testUser.setEmail("priya@example.com");
        testUser.setDisplayName("Priya Sharma");
        testUser = userRepository.save(testUser);
    }

    @Test
    void me_returns_user_when_valid_access_token_cookie() throws Exception {
        String token = jwtService.issueAccessToken(testUser.getId(), testUser.getEmail());

        mockMvc.perform(get("/api/v1/auth/me")
                .cookie(new Cookie("access_token", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("priya@example.com"))
                .andExpect(jsonPath("$.data.displayName").value("Priya Sharma"))
                .andExpect(jsonPath("$.data.id").value(testUser.getId().toString()))
                .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void me_returns_401_when_no_cookie() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void me_returns_401_when_token_is_tampered() throws Exception {
        String token = jwtService.issueAccessToken(testUser.getId(), testUser.getEmail());
        String tampered = token.substring(0, token.length() - 4) + "XXXX";

        mockMvc.perform(get("/api/v1/auth/me")
                .cookie(new Cookie("access_token", tampered)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHENTICATED"));
    }

    @Test
    void me_response_does_not_expose_jwt_in_body() throws Exception {
        String token = jwtService.issueAccessToken(testUser.getId(), testUser.getEmail());

        String responseBody = mockMvc.perform(get("/api/v1/auth/me")
                .cookie(new Cookie("access_token", token)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // AC-3: JWT must never appear in the response body
        org.assertj.core.api.Assertions.assertThat(responseBody).doesNotContain(token);
    }
}

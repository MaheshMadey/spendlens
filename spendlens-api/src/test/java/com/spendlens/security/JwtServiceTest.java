package com.spendlens.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    // Minimum 256-bit (32-byte) secret for HS256
    private static final String SECRET = "test-secret-min-256-bits-exactly-for-unit-tests-only";
    private static final long ACCESS_EXPIRY = 900L;    // 15 min
    private static final long REFRESH_EXPIRY = 604800L; // 7 days

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, ACCESS_EXPIRY, REFRESH_EXPIRY);
    }

    @Test
    void issueAccessToken_returns_valid_token() {
        UUID userId = UUID.randomUUID();
        String email = "priya@example.com";

        String token = jwtService.issueAccessToken(userId, email);

        assertThat(token).isNotBlank();
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    void validateAndParseClaims_extracts_userId_and_email() {
        UUID userId = UUID.randomUUID();
        String email = "mahesh@example.com";

        String token = jwtService.issueAccessToken(userId, email);
        Claims claims = jwtService.validateAndParseClaims(token);

        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.get("email", String.class)).isEqualTo(email);
    }

    @Test
    void extractUserId_returns_correct_uuid() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.issueAccessToken(userId, "arjun@example.com");

        assertThat(jwtService.extractUserId(token)).isEqualTo(userId);
    }

    @Test
    void extractEmail_returns_correct_email() {
        String email = "arjun@example.com";
        String token = jwtService.issueAccessToken(UUID.randomUUID(), email);

        assertThat(jwtService.extractEmail(token)).isEqualTo(email);
    }

    @Test
    void isValid_returns_false_for_tampered_token() {
        String token = jwtService.issueAccessToken(UUID.randomUUID(), "test@example.com");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";

        assertThat(jwtService.isValid(tampered)).isFalse();
    }

    @Test
    void isValid_returns_false_for_empty_string() {
        assertThat(jwtService.isValid("")).isFalse();
    }

    @Test
    void isValid_returns_false_for_null() {
        assertThat(jwtService.isValid(null)).isFalse();
    }

    @Test
    void issueAccessToken_uses_shorter_expiry_than_refresh_token() {
        UUID userId = UUID.randomUUID();
        String access = jwtService.issueAccessToken(userId, "user@example.com");
        String refresh = jwtService.issueRefreshToken(userId, "user@example.com");

        Claims accessClaims = jwtService.validateAndParseClaims(access);
        Claims refreshClaims = jwtService.validateAndParseClaims(refresh);

        assertThat(accessClaims.getExpiration()).isBefore(refreshClaims.getExpiration());
    }

    @Test
    void validateAndParseClaims_throws_JwtException_for_invalid_token() {
        assertThatThrownBy(() -> jwtService.validateAndParseClaims("not.a.valid.jwt"))
                .isInstanceOf(JwtException.class);
    }
}

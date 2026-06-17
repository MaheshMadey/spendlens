package com.spendlens.controller;

import com.spendlens.domain.User;
import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.UserResponse;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.UserRepository;
import com.spendlens.security.CookieUtils;
import com.spendlens.security.JwtService;
import com.spendlens.service.GuestDataSeeder;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final CookieUtils cookieUtils;

    public AuthController(JwtService jwtService, UserRepository userRepository, CookieUtils cookieUtils) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.cookieUtils = cookieUtils;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me(HttpServletRequest request) {
        Optional<String> tokenOpt = extractCookie(request, "access_token");

        if (tokenOpt.isEmpty() || !jwtService.isValid(tokenOpt.get())) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("UNAUTHENTICATED", "Sign in required."));
        }

        UUID userId = jwtService.extractUserId(tokenOpt.get());
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(ApiResponse.ok(toResponse(user))))
                .orElseGet(() -> ResponseEntity.status(401)
                        .body(ApiResponse.error("UNAUTHENTICATED", "Sign in required.")));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<UserResponse>> refresh(
            HttpServletRequest request, HttpServletResponse response) {

        Optional<String> tokenOpt = extractCookie(request, "refresh_token");

        if (tokenOpt.isEmpty() || !jwtService.isValid(tokenOpt.get())) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("UNAUTHENTICATED", "Refresh token invalid or expired."));
        }

        UUID userId = jwtService.extractUserId(tokenOpt.get());
        String email = jwtService.extractEmail(tokenOpt.get());

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("UNAUTHENTICATED", "User not found."));
        }

        String newAccess = jwtService.issueAccessToken(userId, email);
        String newRefresh = jwtService.issueRefreshToken(userId, email);

        cookieUtils.addAccessTokenCookie(response, newAccess);
        cookieUtils.addRefreshTokenCookie(response, newRefresh);

        return ResponseEntity.ok(ApiResponse.ok(toResponse(userOpt.get())));
    }

    @PostMapping("/guest")
    public ResponseEntity<ApiResponse<UserResponse>> guestLogin(HttpServletResponse response) {
        User guest = userRepository.findByEmail(GuestDataSeeder.GUEST_EMAIL)
                .orElseThrow(() -> new ResourceNotFoundException("Guest account not available"));

        String accessToken  = jwtService.issueAccessToken(guest.getId(), guest.getEmail());
        String refreshToken = jwtService.issueRefreshToken(guest.getId(), guest.getEmail());

        cookieUtils.addAccessTokenCookie(response, accessToken);
        cookieUtils.addRefreshTokenCookie(response, refreshToken);

        return ResponseEntity.ok(ApiResponse.ok(toResponse(guest)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse response) {
        cookieUtils.clearAccessTokenCookie(response);
        cookieUtils.clearRefreshTokenCookie(response);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private Optional<String> extractCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return Optional.empty();
        return Arrays.stream(request.getCookies())
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getCreatedAt());
    }
}

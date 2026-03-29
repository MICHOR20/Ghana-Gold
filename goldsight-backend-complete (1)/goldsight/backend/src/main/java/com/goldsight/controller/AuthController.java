package com.goldsight.controller;

import com.goldsight.dto.request.LoginRequest;
import com.goldsight.dto.request.RefreshTokenRequest;
import com.goldsight.dto.request.RegisterRequest;
import com.goldsight.dto.response.ApiResponse;
import com.goldsight.dto.response.AuthResponse;
import com.goldsight.service.AuthService;
import com.goldsight.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController — Public authentication endpoints.
 *
 * POST /api/v1/auth/register       → Create account
 * POST /api/v1/auth/login          → Obtain access + refresh tokens
 * POST /api/v1/auth/refresh        → Exchange refresh token for new access token
 * POST /api/v1/auth/forgot-password → Request password reset email
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService         authService;
    private final NotificationService notificationService;

    /**
     * POST /api/v1/auth/register
     *
     * Request body:
     * {
     *   "firstName": "Theophilus",
     *   "lastName": "Paintsil",
     *   "email": "theo@goldsight.ai",
     *   "organisation": "GoldSight AI",
     *   "password": "Secure@123",
     *   "role": "MINING_OPERATOR"
     * }
     *
     * Response 201: { success, data: { accessToken, refreshToken, tokenType, expiresIn, user } }
     * Response 409: Email already exists
     * Response 400: Validation errors
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        // Fire async welcome email — non-blocking
        notificationService.sendWelcomeEmail(
                request.getEmail(), request.getFirstName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Account created successfully"));
    }

    /**
     * POST /api/v1/auth/login
     *
     * Request body:
     * {
     *   "email": "theo@goldsight.ai",
     *   "password": "Secure@123"
     * }
     *
     * Response 200: { success, data: { accessToken, refreshToken, ... } }
     * Response 401: Invalid credentials
     * Response 401: Account disabled
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    /**
     * POST /api/v1/auth/refresh
     *
     * Request body: { "refreshToken": "eyJ..." }
     *
     * Response 200: new accessToken
     * Response 401: expired or invalid refresh token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed"));
    }

    /**
     * POST /api/v1/auth/forgot-password
     *
     * Request body: { "email": "theo@goldsight.ai" }
     *
     * Always returns 200 — never reveals whether email exists (security).
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @RequestBody Map<String, String> body) {

        String email = body.getOrDefault("email", "").trim();
        if (!email.isBlank()) {
            authService.requestPasswordReset(email);
        }
        return ResponseEntity.ok(
                ApiResponse.success(null,
                        "If an account exists for that email, a reset link has been sent"));
    }
}

package com.goldsight.service;

import com.goldsight.dto.request.LoginRequest;
import com.goldsight.dto.request.RegisterRequest;
import com.goldsight.dto.request.RefreshTokenRequest;
import com.goldsight.dto.response.AuthResponse;
import com.goldsight.exception.EmailAlreadyExistsException;
import com.goldsight.exception.InvalidTokenException;
import com.goldsight.model.User;
import com.goldsight.repository.UserRepository;
import com.goldsight.security.JwtTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtTokenService       jwtTokenService;
    private final AuthenticationManager authenticationManager;

    // Access token lifetime in seconds (matches application.yml 86400000ms = 24h)
    private static final long ACCESS_TOKEN_EXPIRES_IN = 86_400L;

    /**
     * Registers a new user account.
     * Throws EmailAlreadyExistsException if the email is taken.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .organisation(request.getOrganisation())
                .roles(Set.of(request.getRole()))
                .active(true)
                .build();

        User saved = userRepository.save(user);
        log.info("New user registered: {} [role={}]", saved.getEmail(), request.getRole());

        return buildAuthResponse(saved);
    }

    /**
     * Authenticates a user and returns JWT tokens.
     * Spring Security's AuthenticationManager handles the credential check —
     * it throws BadCredentialsException or DisabledException automatically.
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Delegates to DaoAuthenticationProvider → UserDetailsService → BCrypt check
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase().trim(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new InvalidTokenException("User not found"));

        // Stamp last login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("User logged in: {}", user.getEmail());
        return buildAuthResponse(user);
    }

    /**
     * Issues a new access token from a valid refresh token.
     */
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest request) {
        String token = request.getRefreshToken();

        String email = jwtTokenService.extractUsername(token);
        if (email == null) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidTokenException("User not found"));

        if (!jwtTokenService.isTokenValid(token, user)) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        String newAccessToken = jwtTokenService.generateToken(user);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(token)               // keep same refresh token
                .tokenType("Bearer")
                .expiresIn(ACCESS_TOKEN_EXPIRES_IN)
                .user(mapUserInfo(user))
                .build();
    }

    /**
     * Initiates a password reset flow.
     * In production: generate a signed reset token, persist it, and
     * dispatch an email. Here we log it and return success either way
     * (never reveal whether an email exists — security best practice).
     */
    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmail(email.toLowerCase().trim()).ifPresent(user -> {
            // TODO: generate signed reset token, save to DB, send via email service
            String resetToken = jwtTokenService.generatePasswordResetToken(user);
            log.info("Password reset requested for {}. Token (send via email): {}", email, resetToken);
            // emailService.sendPasswordReset(user.getEmail(), resetToken);
        });
        // Always return 200 — don't reveal whether email exists
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(User user) {
        String accessToken  = jwtTokenService.generateToken(user);
        String refreshToken = jwtTokenService.generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(ACCESS_TOKEN_EXPIRES_IN)
                .user(mapUserInfo(user))
                .build();
    }

    private AuthResponse.UserInfo mapUserInfo(User user) {
        return AuthResponse.UserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .organisation(user.getOrganisation())
                .roles(user.getRoles())
                .build();
    }
}

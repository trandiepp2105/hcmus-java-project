package com.hotello.modules.auth.service;

import com.hotello.modules.auth.dto.LoginRequest;
import com.hotello.modules.auth.dto.LoginResponse;
import com.hotello.modules.auth.model.RefreshToken;
import com.hotello.modules.auth.repository.RefreshTokenRepository;
import com.hotello.modules.user.model.User;
import com.hotello.modules.user.repository.UserRepository;
import com.hotello.security.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Authenticate user and generate tokens
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        // Save refresh token to database
        saveRefreshToken(user, refreshToken);

        return new LoginResponse(user.getId(), accessToken, refreshToken, jwtUtil.getRefreshTokenExpiration());
    }

    /**
     * Refresh access token using refresh token
     */
    @Transactional
    public LoginResponse refreshToken(String refreshTokenStr) {
        // Find refresh token in database
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        // Check if token is expired or revoked
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token has expired");
        }

        if (refreshToken.isRevoked()) {
            throw new BadCredentialsException("Refresh token has been revoked");
        }

        // Generate new access token
        String accessToken = jwtUtil.generateAccessToken(refreshToken.getUser().getEmail());

        return new LoginResponse(refreshToken.getUser().getId(), accessToken, refreshTokenStr,
                jwtUtil.getRefreshTokenExpiration());
    }

    /**
     * Logout user by revoking all refresh tokens
     */
    @Transactional
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        refreshTokenRepository.revokeAllByUser(user);
    }

    /**
     * Save refresh token to database
     */
    private void saveRefreshToken(User user, String token) {
        // Revoke all existing refresh tokens for this user
        refreshTokenRepository.revokeAllByUser(user);

        // Create new refresh token
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(token);
        refreshToken.setExpiryDate(Instant.now().plusMillis(jwtUtil.getRefreshTokenExpiration()));
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);
    }
}

package com.joukou.auth.service.impl;

import com.joukou.auth.dto.AuthResponse;
import com.joukou.auth.dto.LoginRequest;
import com.joukou.auth.dto.RegisterRequest;
import com.joukou.auth.entity.User;
import com.joukou.auth.repository.UserRepository;
import com.joukou.auth.service.AuthService;
import com.joukou.auth.util.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    // In-memory token blacklist (consider using Redis in production)
    private final Set<String> tokenBlacklist = ConcurrentHashMap.newKeySet();

    @Autowired
    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build();
        userRepository.save(user);

        String accessToken = jwtTokenProvider.generateToken(request.email());
        String refreshToken = jwtTokenProvider.generateRefreshToken(request.email());

        log.info("User registered successfully: {}", request.email());
        return new AuthResponse(accessToken, refreshToken, "Registration successful");
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String accessToken = jwtTokenProvider.generateToken(request.email());
        String refreshToken = jwtTokenProvider.generateRefreshToken(request.email());

        log.info("User logged in successfully: {}", request.email());
        return new AuthResponse(accessToken, refreshToken, "Login successful");
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        if (isTokenBlacklisted(refreshToken)) {
            throw new IllegalArgumentException("Refresh token has been revoked");
        }

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        String email = jwtTokenProvider.getEmailFromToken(refreshToken);

        // Verify user still exists
        userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String newAccessToken = jwtTokenProvider.generateToken(email);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(email);

        // Blacklist the old refresh token
        tokenBlacklist.add(refreshToken);

        log.info("Token refreshed for user: {}", email);
        return new AuthResponse(newAccessToken, newRefreshToken, "Token refreshed successfully");
    }

    @Override
    public void logout(String token) {
        if (jwtTokenProvider.validateToken(token)) {
            String email = jwtTokenProvider.getEmailFromToken(token);
            tokenBlacklist.add(token);
            log.info("User logged out: {}", email);
        }
    }

    @Override
    public boolean isTokenBlacklisted(String token) {
        return tokenBlacklist.contains(token);
    }
}
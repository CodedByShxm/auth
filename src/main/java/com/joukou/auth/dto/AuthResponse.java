package com.joukou.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String message
) {}
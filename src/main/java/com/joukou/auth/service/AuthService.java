package com.joukou.auth.service;


import com.joukou.auth.dto.*;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
    void logout(String token);
    boolean isTokenBlacklisted(String token);
}

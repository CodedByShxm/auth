package com.joukou.auth.service.impl;


import com.joukou.auth.dto.AuthResponse;
import com.joukou.auth.dto.LoginRequest;
import com.joukou.auth.dto.RegisterRequest;
import com.joukou.auth.entity.User;
import com.joukou.auth.repository.UserRepository;
import com.joukou.auth.util.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

 class AuthServiceImplTests {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;

    @InjectMocks private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

    }

    @Test
    void register_ShouldSaveUserAndReturnToken() {
        RegisterRequest request = new RegisterRequest("john", "password");
        when(userRepository.existsByEmail("john")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(jwtTokenProvider.generateToken("john")).thenReturn("jwt-token");


        AuthResponse response = authService.register(request);
        String token = response.accessToken();

        verify(userRepository).save(any(User.class));
        assertEquals("jwt-token", token);
    }

    @Test
    void register_ShouldThrow_WhenUserExists() {
        RegisterRequest request = new RegisterRequest("john", "password");
        when(userRepository.existsByEmail("john")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsValid() {
        LoginRequest loginRequest = new LoginRequest("john","password");
        User user = User.builder().email("john").password("encoded").build();
        when(userRepository.findByEmail("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded")).thenReturn(true);
        when(jwtTokenProvider.generateToken("john")).thenReturn("jwt-token");

        AuthResponse response = authService.login(loginRequest);
        String token = response.accessToken();

        assertEquals("jwt-token", token);
    }

    @Test
    void login_ShouldThrow_WhenPasswordInvalid() {
        LoginRequest loginRequest = new LoginRequest("john","password");

        User user = User.builder().email("john").password("encoded").build();
        when(userRepository.findByEmail("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.login(loginRequest));
    }
}

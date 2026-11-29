package com.hotel.auth.service;

import com.hotel.auth.dto.AuthResponse;
import com.hotel.auth.dto.LoginRequest;
import com.hotel.auth.dto.RegisterRequest;
import com.hotel.auth.entity.User;
import com.hotel.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("testguest");
        registerRequest.setEmail("guest@example.com");
        registerRequest.setPassword("secret123");
        registerRequest.setFullName("Test Guest");
        registerRequest.setRole("ROLE_GUEST");

        loginRequest = new LoginRequest("testguest", "secret123");

        user = new User("testguest", "guest@example.com", "encodedSecret", "ROLE_GUEST", "Test Guest", "1234567890");
        user.setId(1L);
    }

    @Test
    void testRegister_Success() {
        when(userRepository.existsByUsername("testguest")).thenReturn(false);
        when(userRepository.existsByEmail("guest@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encodedSecret");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(1L, "testguest", "ROLE_GUEST")).thenReturn("jwt.token.here");
        when(jwtService.getExpirationTime()).thenReturn(86400000L);

        AuthResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("testguest", response.getUsername());
        assertEquals("ROLE_GUEST", response.getRole());
        assertEquals("jwt.token.here", response.getToken());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegister_DuplicateUsername_ThrowsException() {
        when(userRepository.existsByUsername("testguest")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            authService.register(registerRequest);
        });

        assertTrue(ex.getMessage().contains("already taken"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() {
        when(userRepository.findByUsername("testguest")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "encodedSecret")).thenReturn(true);
        when(jwtService.generateToken(1L, "testguest", "ROLE_GUEST")).thenReturn("jwt.token.here");
        when(jwtService.getExpirationTime()).thenReturn(86400000L);

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("testguest", response.getUsername());
        assertEquals("jwt.token.here", response.getToken());
    }

    @Test
    void testLogin_InvalidPassword_ThrowsException() {
        when(userRepository.findByUsername("testguest")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "encodedSecret")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> {
            authService.login(loginRequest);
        });
    }
}

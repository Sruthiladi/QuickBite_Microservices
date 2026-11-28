
package com.quickbite.auth.service;

import com.quickbite.auth.entity.User;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {

        user = new User();

        user.setName("Test User");
        user.setEmail("user@quickbite.com");
        user.setPassword("password123");
        user.setRole("USER");
    }

    // Test 1: Successful registration
    @Test
    void testRegisterSuccess() {

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password123"))
                .thenReturn("encryptedPassword");

        String result = authService.register(user);

        assertEquals("User registered successfully", result);

        assertEquals("USER", user.getRole());

        assertEquals("encryptedPassword", user.getPassword());

        verify(userRepository, times(1)).save(user);
    }

    // Test 2: Duplicate email registration
    @Test
    void testRegisterDuplicateEmail() {

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        String result = authService.register(user);

        assertEquals("Email already registered", result);

        verify(userRepository, never()).save(any(User.class));
    }

    // Test 3: Successful login
    @Test
    void testLoginSuccess() {

        user.setPassword("encryptedPassword");

        when(userRepository.findByEmail("user@quickbite.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123", "encryptedPassword"))
                .thenReturn(true);

        when(jwtUtil.generateToken(
                "user@quickbite.com", "USER"))
                .thenReturn("mock-jwt-token");

        String token = authService.login(
                "user@quickbite.com", "password123");

        assertEquals("mock-jwt-token", token);

        verify(jwtUtil).generateToken(
                "user@quickbite.com", "USER");
    }

    // Test 4: Incorrect password
    @Test
    void testLoginInvalidPassword() {

        user.setPassword("encryptedPassword");

        when(userRepository.findByEmail("user@quickbite.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword", "encryptedPassword"))
                .thenReturn(false);

        assertThrows(RuntimeException.class, () ->
                authService.login(
                        "user@quickbite.com", "wrongPassword"));

        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    // Test 5: User does not exist
    @Test
    void testLoginUserNotFound() {

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                authService.login(
                        "unknown@gmail.com", "password123"));

        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }
}

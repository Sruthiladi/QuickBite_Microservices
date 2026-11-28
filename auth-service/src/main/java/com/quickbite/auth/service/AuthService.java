package com.quickbite.auth.service;

import com.quickbite.auth.entity.User;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // REGISTER
    public String register(User user) {

        // Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return "Email already registered";
        }

        // Default role
        
            user.setRole("USER");
        

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        userRepository.save(user);

        return "User registered successfully";
    }

    // LOGIN
    public String login(String email, String password) {

        User existingUser = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid email or password")
                );

        // Check password
        if (!passwordEncoder.matches(
                password,
                existingUser.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        // Generate JWT
        return jwtUtil.generateToken(
                existingUser.getEmail(),
                existingUser.getRole()
        );
    }
}
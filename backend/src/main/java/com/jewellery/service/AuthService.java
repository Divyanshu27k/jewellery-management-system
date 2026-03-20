package com.jewellery.service;

import com.jewellery.model.User;
import com.jewellery.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.jewellery.security.JwtUtil;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private static final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public Map<String, Object> login(String username, String password) {

        System.out.println("[LOGIN DEBUG] Attempting login for user: " + username);
        User user = userRepository.findByUsername(username.toLowerCase())
                .orElse(null);

        if (user == null) {
            System.out.println("[LOGIN DEBUG] User NOT found: " + username);
            throw new RuntimeException("User not found: " + username);
        }

        System.out.println("[LOGIN DEBUG] User found. ID: " + user.getId() + ", Active: " + user.isActive());

        if (!user.isActive()) {
            throw new RuntimeException("Account is deactivated. Contact administrator.");
        }

        boolean matches = passwordEncoder.matches(password, user.getPassword());
        System.out.println("[LOGIN DEBUG] Password matches: " + matches);

        if (!matches) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        return Map.of(
                "token", token,
                "userId", user.getId(),
                "username", user.getUsername(),
                "role", user.getRole());
    }

    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            byte[] randomBytes = new byte[24];
            secureRandom.nextBytes(randomBytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
            userRepository.save(user);

            // In a real app, this URL should be read from application.properties /
            // environment
            String resetLink = "http://localhost:5173/reset-password?token=" + token;
            emailService.sendPasswordResetEmail(user.getEmail(), resetLink);
        });
        // We always return success essentially, done at the controller level
    }

    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired reset token"));

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}

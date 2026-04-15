package com.cts.medichain.service;

import com.cts.medichain.dto.UserRegisterRequest;
import com.cts.medichain.entity.User;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

//import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    /* ✅ REGISTER (NO ROLE INPUT) */
    public void register(UserRegisterRequest dto) {

        if (userRepository.existsByUsername(dto.getUsername()))
            throw new InvalidRequestException("Username already exists");

        if (userRepository.existsByEmail(dto.getEmail()))
            throw new InvalidRequestException("Email already exists");

        if (userRepository.existsByPhone(dto.getPhone()))
            throw new InvalidRequestException("Phone already exists");

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .password(encoder.encode(dto.getPassword()))
                .role("UNASSIGNED")
                .active(false)
                .build();

        userRepository.save(user);

        auditLogService.logAction(
                "REGISTER_USER",
                "USER",
                user.getId(),
                "User self‑registered"
        );
    }

    public User loginValidate(String username, String rawPassword) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidRequestException("Invalid credentials"));

        if (!encoder.matches(rawPassword, user.getPassword()))
            throw new InvalidRequestException("Invalid credentials");

        if (!Boolean.TRUE.equals(user.getActive()))
            throw new InvalidRequestException("User not activated");

        return user;
    }

    /* ✅ FORGOT USERNAME */
    public String forgotUsername(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidRequestException("Email not found"));

        auditLogService.logAction(
                "FORGOT_USERNAME", "USER", user.getId(),
                "Forgot username accessed"
        );

        return user.getUsername();
    }

    /* ✅ FORGOT PASSWORD */
    public void resetPassword(String email, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidRequestException("Email not found"));

        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);

        auditLogService.logAction(
                "RESET_PASSWORD", "USER", user.getId(),
                "Password reset"
        );
    }
}

package com.cts.medichain.controller;

import com.cts.medichain.dto.ForgotPasswordRequest;
import com.cts.medichain.dto.LoginRequest;
import com.cts.medichain.dto.LoginResponse;
import com.cts.medichain.dto.UserRegisterRequest;
import com.cts.medichain.entity.User;
import com.cts.medichain.security.JwtUtil;
import com.cts.medichain.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/prelogin")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody UserRegisterRequest req) {
        userService.register(req);
        return ResponseEntity.ok("Registered successfully. Await admin approval.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        User user = userService.loginValidate(
                req.getUsername(), req.getPassword());

        String token = jwtUtil.generateToken(
                user.getUsername(), user.getRole());

        return ResponseEntity.ok(
                new LoginResponse(token, user.getUsername(), user.getRole())
        );
    }

    @GetMapping("/forgot-username")
    public ResponseEntity<String> forgotUsername(@RequestParam String email) {
        return ResponseEntity.ok(userService.forgotUsername(email));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest req) {
        userService.resetPassword(req.getEmail(), req.getNewPassword());
        return ResponseEntity.ok("Password reset successful");
    }
}

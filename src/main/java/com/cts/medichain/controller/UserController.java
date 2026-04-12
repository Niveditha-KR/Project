package com.cts.medichain.controller;

import com.cts.medichain.dto.LoginRequest;
import com.cts.medichain.dto.LoginResponse;
import com.cts.medichain.entity.User;
import com.cts.medichain.security.JwtUtil;
import com.cts.medichain.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/prelogin")
public class UserController {

    @Autowired
    private UserService userService;

    // Registration API
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {

    		try {
    			userService.register(user);
    			return ResponseEntity.ok("User registered successfully");
    		} 
    		catch (RuntimeException e) {
    			return ResponseEntity.badRequest().body(e.getMessage());
    		}
    }

    

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        Optional<User> userOpt =
                userService.login(request.getUsername(), request.getPassword());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        User user = userOpt.get();

        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getRole()
        );

        return ResponseEntity.ok(
                new LoginResponse(token, user.getUsername(), user.getRole())
        );
    }

    // Forgot Username API
    @GetMapping("/forgot-username")
    public ResponseEntity<String> forgotUsername(@RequestParam String email) {
        Optional<String> username = userService.forgotUsername(email);
        return username.map(ResponseEntity::ok).orElse(ResponseEntity.status(404).body("Email not found"));
    }

    // Forgot Password API
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email, @RequestParam String newPassword) {
        boolean updated = userService.resetPassword(email, newPassword);
        return updated ? ResponseEntity.ok("Password reset successful") : ResponseEntity.status(404).body("Email not found");
    }
}

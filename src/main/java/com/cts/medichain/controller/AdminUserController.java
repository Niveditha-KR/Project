package com.cts.medichain.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.medichain.dto.UserResponse;
import com.cts.medichain.entity.User;
import com.cts.medichain.repository.UserRepository;
import com.cts.medichain.service.UserService;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('Admin')")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;
    

    @Autowired
    private UserService userService;


    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @PatchMapping("/{id}/activate")
    public String activateUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(true);
        userRepository.save(user);
        return "User activated";
    }

    @PatchMapping("/{id}/deactivate")
    public String deactivateUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        userRepository.save(user);
        return "User deactivated";
    }
}
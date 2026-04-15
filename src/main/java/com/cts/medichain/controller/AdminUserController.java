package com.cts.medichain.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.medichain.dto.AssignRoleRequest;
import com.cts.medichain.dto.UserResponse;
import com.cts.medichain.repository.UserRepository;
import com.cts.medichain.service.AdminUserService;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('Admin')")
public class AdminUserController {

    private final AdminUserService adminService;
    private final UserRepository userRepository;

    public AdminUserController(AdminUserService adminService,
                               UserRepository userRepository) {
        this.adminService = adminService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<UserResponse> listUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @PatchMapping("/{id}/activate")
    public String activate(@PathVariable Long id) {
        adminService.activate(id);
        return "User activated";
    }

    @PatchMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id) {
        adminService.deactivate(id);
        return "User deactivated";
    }

    @PatchMapping("/{id}/role")
    public String assignRole(@PathVariable Long id,
                             @RequestBody AssignRoleRequest req) {
        adminService.assignRole(id, req.getRole());
        return "Role assigned";
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        adminService.delete(id);
        return "User deleted";
    }
}
package com.cts.medichain.service;

import com.cts.medichain.entity.User;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public AdminUserService(UserRepository userRepository,
                            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("User not found"));
    }

    public void activate(Long id) {
        User u = getUser(id);
        u.setActive(true);
        userRepository.save(u);
        auditLogService.logAction("ACTIVATE_USER", "USER", id, "User activated");
    }

    public void deactivate(Long id) {
        User u = getUser(id);
        u.setActive(false);
        userRepository.save(u);
        auditLogService.logAction("DEACTIVATE_USER", "USER", id, "User deactivated");
    }

    public void assignRole(Long id, String role) {
        User u = getUser(id);
        u.setRole(role);
        userRepository.save(u);
        auditLogService.logAction("ASSIGN_ROLE", "USER", id, "Role assigned: " + role);
    }

    public void delete(Long id) {
        User u = getUser(id);
        userRepository.delete(u);
        auditLogService.logAction("DELETE_USER", "USER", id, "User deleted");
    }
}
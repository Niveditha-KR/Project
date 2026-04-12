package com.cts.medichain.service;

import com.cts.medichain.entity.AuditLog;
import com.cts.medichain.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // ✅ Create audit log entry
    public void logAction(
            String action,
            String resourceType,
            Long resourceId,
            String details
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String username =
                (auth != null && auth.isAuthenticated())
                        ? auth.getName()
                        : "SYSTEM";

        AuditLog log = AuditLog.builder()
                .username(username)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .details(details)
                .build();

        auditLogRepository.save(log);
    }

    // ✅ Fetch all logs
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }
}
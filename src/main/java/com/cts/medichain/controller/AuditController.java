package com.cts.medichain.controller;

import com.cts.medichain.entity.AuditLog;
import com.cts.medichain.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogService auditLogService;

    // ✅ RBAC applied
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @GetMapping("/logs")
    public List<AuditLog> getAuditLogs() {
        return auditLogService.getAllLogs();
    }
}
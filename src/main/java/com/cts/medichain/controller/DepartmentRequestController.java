package com.cts.medichain.controller;

import com.cts.medichain.dto.DepartmentRequestCreateDTO;
import com.cts.medichain.entity.DepartmentRequest;
import com.cts.medichain.service.DepartmentRequestService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/department-requests")
public class DepartmentRequestController {

    private final DepartmentRequestService service;

    public DepartmentRequestController(DepartmentRequestService service) {
        this.service = service;
    }

    // ✅ Only DOCTOR and NURSE can create requests
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    @PostMapping
    public String createRequest(
            @RequestBody DepartmentRequestCreateDTO dto) {

        service.createRequest(dto);
        return "Department request created successfully";
    }

    // ✅ Only DEPARTMENT_HEAD can approve
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    @PutMapping("/{requestId}/approve")
    public String approveRequest(
            @PathVariable Integer requestId,
            Authentication authentication) {

        service.approve(requestId, authentication.getName());
        return "Request approved";
    }

    // ✅ Only DEPARTMENT_HEAD can reject
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    @PutMapping("/{requestId}/reject")
    public String rejectRequest(
            @PathVariable Integer requestId,
            Authentication authentication) {

        service.reject(requestId, authentication.getName());
        return "Request rejected";
    }

    // ✅ View allowed for DOCTOR, NURSE, ADMIN, DEPARTMENT_HEAD
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN','DEPARTMENT_HEAD')")
    @GetMapping("/{requestId}")
    public DepartmentRequest viewRequest(@PathVariable Integer requestId) {
        return service.view(requestId);
    }
}
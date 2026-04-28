package com.cts.medichain.controller;

import com.cts.medichain.entity.DeliveryRecord;
import com.cts.medichain.service.DeliveryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;

    public DeliveryController(DeliveryService service) {
        this.service = service;
    }

    // ✅ ADMIN, STORE
    @PreAuthorize("hasAnyRole('ADMIN','STORE')")
    @PostMapping
    public String createDelivery(
            @RequestBody Map<String, Object> body,
            Authentication auth) {

        Integer requestId =
                Integer.parseInt(body.get("requestId").toString());
        Integer quantity =
                Integer.parseInt(body.get("quantity").toString());

        service.createDelivery(requestId, quantity, auth.getName());
        return "Delivery record created";
    }

    // ✅ ADMIN, STORE, DEPARTMENT_HEAD
    @PreAuthorize("hasAnyRole('ADMIN','STORE','DEPARTMENT_HEAD')")
    @GetMapping
    public List<DeliveryRecord> listDeliveries(
            @RequestParam(required = false) Integer requestId) {

        return service.listDeliveries(requestId);
    }

    // ✅ DOCTOR, NURSE, DEPARTMENT_HEAD
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE','DEPARTMENT_HEAD')")
    @PostMapping("/proof-of-receipt")
    public String uploadProof(@RequestBody Map<String, Object> body) {

        Integer deliveryId =
                Integer.parseInt(body.get("deliveryId").toString());
        Integer departmentId =
                Integer.parseInt(body.get("departmentId").toString());
        String fileUri = body.get("fileUri").toString();

        service.uploadProof(deliveryId, departmentId, fileUri);
        return "Proof of receipt uploaded";
    }

    // ✅ ADMIN, DEPARTMENT_HEAD
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    @PutMapping("/{deliveryId}/close")
    public String closeRequest(@PathVariable Integer deliveryId) {

        service.closeRequest(deliveryId);
        return "Request closed successfully";
    }
}
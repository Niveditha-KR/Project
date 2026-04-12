package com.cts.medichain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "department_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Integer requestId;

    @Column(name = "department_id", nullable = false)
    private Integer departmentId;

    // ✅ NEW COLUMN (JSON stored as TEXT)
    @Column(name = "product_ids_json", columnDefinition = "TEXT")
    private String productIdsJson;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private String status; // PENDING / APPROVED / REJECTED

    @CreationTimestamp
    @Column(name = "requested_at", updatable = false)
    private LocalDateTime requestedAt;

    // ✅ JWT-aligned
    @Column(name = "approved_by")
    private String approvedBy;
}
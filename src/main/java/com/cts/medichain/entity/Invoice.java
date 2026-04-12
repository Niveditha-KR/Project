package com.cts.medichain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId;

    // Link to DepartmentRequest
    private Long requestId;

    private Long departmentId;

    //@Min(value = 1, message = "Amount must be greater than zero")
    private Double amount;

    @CreationTimestamp
    private LocalDateTime issuedAt;

   // @NotBlank
    private String status; // UNPAID, PAID

    private String fileUri;
}
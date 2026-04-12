package com.cts.medichain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "proof_of_receipt")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProofOfReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer proofId;

    @Column(nullable = false)
    private Integer deliveryId;

    @Column(nullable = false)
    private Integer departmentId;

    @Column(nullable = false)
    private String fileUri;

    @CreationTimestamp
    private LocalDateTime receivedAt;

    @Column(nullable = false)
    private String status; // RECEIVED
}
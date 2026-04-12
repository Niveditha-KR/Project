package com.cts.medichain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer deliveryId;

    @Column(nullable = false)
    private Integer requestId;

    // ✅ taken from JWT username
    @Column(nullable = false)
    private String deliveredBy;

    @CreationTimestamp
    private LocalDateTime deliveredAt;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private String status; // DELIVERED / CLOSED
}
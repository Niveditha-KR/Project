package com.cts.medichain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long supplierId;

    //@NotBlank(message = "Supplier name is required")
    private String name;

    private String contactInfo;
    private String status; // ACTIVE / INACTIVE
}
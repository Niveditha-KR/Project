package com.cts.medichain.dto;
 
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplierOrderDTO {
    private Long orderId;
    private Long supplierId;
    private String productIdsJSON; // Matches the entity's JSON storage requirement [cite: 43]
    private Integer quantity;
    private LocalDateTime orderedAt;
    private String status;
}
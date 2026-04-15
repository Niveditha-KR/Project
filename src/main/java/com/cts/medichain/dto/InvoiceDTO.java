package com.cts.medichain.dto;
 
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDTO {
    private Long invoiceId;
    private Long departmentId;
    private Double amount;
    private LocalDateTime issuedAt;
    private String status;
    private String fileUri; // Stores the URI for the digital invoice copy [cite: 68]
}
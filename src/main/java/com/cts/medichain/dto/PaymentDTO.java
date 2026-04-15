package com.cts.medichain.dto;
 
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {
    private Long paymentId;
    private Long invoiceId;
    private LocalDateTime paidAt;
    private Double amount;
    private String method;
    private String status;
}
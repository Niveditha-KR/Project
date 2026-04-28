package com.cts.medichain.controller;
 
import com.cts.medichain.dto.PaymentDTO;
import com.cts.medichain.service.PaymentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
 
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
 
    private final PaymentService paymentService;
 
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
 
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @PostMapping
    public PaymentDTO recordPayment(@RequestBody PaymentDTO paymentDTO) {
        // ✅ Updated: Now accepts and returns PaymentDTO
        return paymentService.processPayment(paymentDTO);
    }
 
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @GetMapping
    public List<PaymentDTO> getAllPayments() {
        // ✅ Updated: Service now returns List<PaymentDTO>
        return paymentService.getAllPayments();
    }
}
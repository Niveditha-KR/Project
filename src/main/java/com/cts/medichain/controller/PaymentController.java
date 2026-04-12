package com.cts.medichain.controller;

import com.cts.medichain.entity.Payment;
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

    @PreAuthorize("hasAnyRole('Admin', 'FINANCE')")
    @PostMapping
    public Payment recordPayment(@RequestBody Payment payment) {
        return paymentService.processPayment(payment);
    }

    @PreAuthorize("hasAnyRole('Admin','FINANCE')")
    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }
}
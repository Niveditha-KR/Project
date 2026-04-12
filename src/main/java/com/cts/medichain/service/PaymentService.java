package com.cts.medichain.service;

import com.cts.medichain.entity.Invoice;
import com.cts.medichain.entity.Payment;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.InvoiceRepository;
import com.cts.medichain.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final InvoiceRepository invoiceRepo;

    public PaymentService(
            PaymentRepository paymentRepo,
            InvoiceRepository invoiceRepo) {
        this.paymentRepo = paymentRepo;
        this.invoiceRepo = invoiceRepo;
    }

    public Payment processPayment(Payment payment) {

        Invoice invoice = invoiceRepo.findById(payment.getInvoiceId())
                .orElseThrow(() ->
                        new InvalidRequestException(
                                "Invoice not found for payment"));

        if ("PAID".equals(invoice.getStatus())) {
            throw new InvalidRequestException("Invoice already paid");
        }

        if (payment.getAmount() <= 0) {
            throw new InvalidRequestException("Payment amount must be > 0");
        }

        payment.setStatus("SUCCESS");
        Payment saved = paymentRepo.save(payment);

        invoice.setStatus("PAID");
        invoiceRepo.save(invoice);

        return saved;
    }

    public List<Payment> getAllPayments() {
        return paymentRepo.findAll();
    }
}
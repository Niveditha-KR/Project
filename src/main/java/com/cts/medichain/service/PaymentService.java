package com.cts.medichain.service;
 
import com.cts.medichain.dto.PaymentDTO;
import com.cts.medichain.entity.Invoice;
import com.cts.medichain.entity.Payment;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.InvoiceRepository;
import com.cts.medichain.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
import java.util.stream.Collectors;
 
@Service
@Transactional // ✅ Ensures Payment, Invoice status, and Audit Log are atomic
public class PaymentService {
 
    private final PaymentRepository paymentRepo;
    private final InvoiceRepository invoiceRepo;
    private final AuditLogService auditLogService;
 
    public PaymentService(
            PaymentRepository paymentRepo,
            InvoiceRepository invoiceRepo,
            AuditLogService auditLogService) {
        this.paymentRepo = paymentRepo;
        this.invoiceRepo = invoiceRepo;
        this.auditLogService = auditLogService;
    }
 
    /**
     * Processes a payment from DTO, updates the linked invoice status, and logs the audit.
     */
    public PaymentDTO processPayment(PaymentDTO paymentDTO) {
 
        // 1. Validate the Invoice exists
        Invoice invoice = invoiceRepo.findById(paymentDTO.getInvoiceId())
                .orElseThrow(() ->
                        new InvalidRequestException("Invoice not found for payment"));
 
        // 2. Business Logic Validations
        if ("PAID".equals(invoice.getStatus())) {
            throw new InvalidRequestException("Invoice already paid");
        }
 
        if (paymentDTO.getAmount() == null || paymentDTO.getAmount() <= 0) {
            throw new InvalidRequestException("Payment amount must be > 0");
        }
 
        // 3. Map DTO to Entity & Save Payment
        Payment payment = new Payment();
        payment.setInvoiceId(paymentDTO.getInvoiceId());
        payment.setAmount(paymentDTO.getAmount());
        payment.setMethod(paymentDTO.getMethod());
        payment.setStatus("SUCCESS");
        Payment saved = paymentRepo.save(payment);
 
        // 4. Update Invoice Status
        invoice.setStatus("PAID");
        invoiceRepo.save(invoice);
 
        // 5. ✅ AUDIT LOG ENTRY
        auditLogService.logAction(
                "PROCESS_PAYMENT",
                "PAYMENT",
                saved.getPaymentId(),
                "Payment of " + saved.getAmount() + " processed for Invoice ID: " + saved.getInvoiceId()
        );
 
        return mapToDTO(saved);
    }
 
    /**
     * Retrieves all payments as DTOs.
     */
    public List<PaymentDTO> getAllPayments() {
        return paymentRepo.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
 
    /**
     * Helper method to map Entity to DTO
     */
    private PaymentDTO mapToDTO(Payment payment) {
        return new PaymentDTO(
                payment.getPaymentId(),
                payment.getInvoiceId(),
                payment.getPaidAt(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getStatus()
        );
    }
}
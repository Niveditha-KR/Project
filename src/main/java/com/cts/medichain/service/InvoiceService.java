package com.cts.medichain.service;
 
import com.cts.medichain.dto.InvoiceDTO;
import com.cts.medichain.entity.Invoice;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
import java.util.stream.Collectors;
 
@Service
public class InvoiceService {
 
    private final InvoiceRepository invoiceRepo;
    private final AuditLogService auditLogService;
 
    public InvoiceService(InvoiceRepository invoiceRepo, AuditLogService auditLogService) {
        this.invoiceRepo = invoiceRepo;
        this.auditLogService = auditLogService;
    }
 
    /**
     * Creates a new invoice from DTO, sets status to UNPAID, and logs the action.
     */
    @Transactional
    public InvoiceDTO createInvoice(InvoiceDTO invoiceDTO) {
 
        if (invoiceDTO.getAmount() == null || invoiceDTO.getAmount() <= 0) {
            throw new InvalidRequestException("Invoice amount must be > 0");
        }
 
        // Map DTO to Entity
        Invoice invoice = new Invoice();
        invoice.setDepartmentId(invoiceDTO.getDepartmentId());
        invoice.setAmount(invoiceDTO.getAmount());
        invoice.setFileUri(invoiceDTO.getFileUri());
        invoice.setStatus("UNPAID");
 
        Invoice savedInvoice = invoiceRepo.save(invoice);
 
        // ✅ AUDIT LOG ENTRY
        auditLogService.logAction(
                "CREATE_INVOICE",
                "INVOICE",
                savedInvoice.getInvoiceId(),
                "Invoice generated for amount: " + savedInvoice.getAmount()
        );
 
        return mapToDTO(savedInvoice);
    }
 
    /**
     * Retrieves all invoices and returns them as DTOs.
     */
    public List<InvoiceDTO> getAllInvoices() {
        return invoiceRepo.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
 
    /**
     * Retrieves a single invoice by ID and maps it to a DTO.
     */
    public InvoiceDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Invoice not found"));
        return mapToDTO(invoice);
    }
 
    /**
     * Helper method to map Entity to DTO
     */
    private InvoiceDTO mapToDTO(Invoice invoice) {
        return new InvoiceDTO(
                invoice.getInvoiceId(),
                invoice.getDepartmentId(),
                invoice.getAmount(),
                invoice.getIssuedAt(),
                invoice.getStatus(),
                invoice.getFileUri()
        );
    }
}
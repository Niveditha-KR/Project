package com.cts.medichain.controller;
 
import com.cts.medichain.dto.InvoiceDTO;
import com.cts.medichain.service.InvoiceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
 
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
 
    private final InvoiceService invoiceService;
 
    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }
 
    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public InvoiceDTO createInvoice(@RequestBody InvoiceDTO invoiceDTO) {
        // ✅ Now accepts and returns InvoiceDTO
        return invoiceService.createInvoice(invoiceDTO);
    }
 
    @PreAuthorize("hasAnyRole('Admin','FINANCE')")
    @GetMapping
    public List<InvoiceDTO> getAllInvoices() {
        // ✅ Service now returns List<InvoiceDTO>
        return invoiceService.getAllInvoices();
    }
 
    @PreAuthorize("hasAnyRole('Admin','FINANCE')")
    @GetMapping("/{id}")
    public InvoiceDTO getInvoice(@PathVariable Long id) {
        // ✅ Service now returns a single InvoiceDTO
        return invoiceService.getInvoiceById(id);
    }
}
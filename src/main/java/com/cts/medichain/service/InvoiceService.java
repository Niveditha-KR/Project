package com.cts.medichain.service;

import com.cts.medichain.entity.Invoice;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepo;

    public InvoiceService(InvoiceRepository invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
    }

    public Invoice createInvoice(Invoice invoice) {

        if (invoice.getAmount() == null || invoice.getAmount() <= 0) {
            throw new InvalidRequestException("Invoice amount must be > 0");
        }

        invoice.setStatus("UNPAID");
        return invoiceRepo.save(invoice);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepo.findAll();
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepo.findById(id)
                .orElseThrow(() ->
                        new InvalidRequestException("Invoice not found"));
    }
}
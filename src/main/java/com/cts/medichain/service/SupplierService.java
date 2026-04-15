package com.cts.medichain.service;
 
import com.cts.medichain.dto.SupplierDTO;
import com.cts.medichain.entity.Supplier;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
import java.util.stream.Collectors;
 
@Service
public class SupplierService {
 
    private final SupplierRepository supplierRepo;
    private final AuditLogService auditLogService;
 
    public SupplierService(SupplierRepository supplierRepo, AuditLogService auditLogService) {
        this.supplierRepo = supplierRepo;
        this.auditLogService = auditLogService;
    }
 
    /**
     * Retrieves all suppliers and maps them to DTOs.
     */
    public List<SupplierDTO> getAllSuppliers() {
        return supplierRepo.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
 
    /**
     * Saves a supplier using DTO input and returns a DTO result.
     */
    @Transactional
    public SupplierDTO saveSupplier(SupplierDTO supplierDTO) {
 
        if (supplierDTO.getName() == null || supplierDTO.getName().trim().isEmpty()) {
            throw new InvalidRequestException("Supplier name cannot be empty");
        }
 
        // Map DTO to Entity
        Supplier supplier = new Supplier();
        supplier.setName(supplierDTO.getName());
        supplier.setContactInfo(supplierDTO.getContactInfo());
        supplier.setStatus("ACTIVE");
 
        Supplier savedSupplier = supplierRepo.save(supplier);
 
        // ✅ AUDIT LOG ENTRY
        auditLogService.logAction(
                "CREATE_SUPPLIER",
                "SUPPLIER",
                savedSupplier.getSupplierId(),
                "New supplier added: " + savedSupplier.getName()
        );
 
        return mapToDTO(savedSupplier);
    }
 
    /**
     * Helper method to map Entity to DTO
     */
    private SupplierDTO mapToDTO(Supplier supplier) {
        return new SupplierDTO(
                supplier.getSupplierId(),
                supplier.getName(),
                supplier.getContactInfo(),
                supplier.getStatus()
        );
    }
}
package com.cts.medichain.controller;
 
import com.cts.medichain.dto.SupplierDTO;
import com.cts.medichain.service.SupplierService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
 
@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {
 
    private final SupplierService supplierService;
 
    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }
 
    @PreAuthorize("hasAnyRole('Admin','PROCUREMENT')")
    @GetMapping
    public List<SupplierDTO> listSuppliers() {
        // Updated to return List<SupplierDTO>
        return supplierService.getAllSuppliers();
    }
 
    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public SupplierDTO createSupplier(@RequestBody SupplierDTO supplierDTO) {
        // ✅ CHANGED: Accepting SupplierDTO and returning SupplierDTO
        return supplierService.saveSupplier(supplierDTO);
    }
}
package com.cts.medichain.controller;

import com.cts.medichain.entity.Supplier;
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
    public List<Supplier> listSuppliers() {
        return supplierService.getAllSuppliers();
    }

    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public Supplier createSupplier(@RequestBody Supplier supplier) {
        return supplierService.saveSupplier(supplier);
    }
}

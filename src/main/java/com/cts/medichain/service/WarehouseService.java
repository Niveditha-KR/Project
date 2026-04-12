package com.cts.medichain.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cts.medichain.entity.Warehouse;
import com.cts.medichain.repository.WarehouseRepository;

@Service
public class WarehouseService {

    @Autowired
    private WarehouseRepository warehouseRepository;
    
    @Autowired private AuditLogService auditLogService;

    public Warehouse createWarehouse(Warehouse warehouse) {
    		warehouse.setActive(true);

    		Warehouse saved = warehouseRepository.save(warehouse);

        // ✅ THIS WAS MISSING
        auditLogService.logAction(
                "CREATE_WAREHOUSE",
                "WAREHOUSE",
                saved.getWarehouseId(),
                "Warehouse created: " + saved.getName()
        );

        return saved;

    }

    public List<Warehouse> listWarehouses() {
        return warehouseRepository.findAll();
    }
}
package com.cts.medichain.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cts.medichain.entity.InventoryItem;
import com.cts.medichain.entity.Warehouse;
import com.cts.medichain.repository.InventoryRepository;
import com.cts.medichain.repository.WarehouseRepository;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    // ✅ ADD THIS
    @Autowired
    private AuditLogService auditLogService;

    public InventoryItem createInventory(InventoryItem inventoryItem) {

        if (inventoryItem.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Long warehouseId = inventoryItem.getWarehouse().getWarehouseId();

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));

        inventoryItem.setWarehouse(warehouse);
        inventoryItem.setStatus("AVAILABLE");

        InventoryItem saved = inventoryRepository.save(inventoryItem);

        // ✅ AUDIT LOG
        auditLogService.logAction(
                "CREATE_INVENTORY",
                "INVENTORY",
                saved.getItemId(),
                "Inventory created for productId=" + saved.getProductId()
                        + ", warehouseId=" + warehouse.getWarehouseId()
                        + ", quantity=" + saved.getQuantity()
        );

        return saved;
    }

    public List<InventoryItem> listInventory(Long warehouseId) {
        return inventoryRepository.findByWarehouse_WarehouseId(warehouseId);
    }
}
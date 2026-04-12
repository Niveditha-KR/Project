package com.cts.medichain.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.medichain.entity.InventoryItem;
import com.cts.medichain.entity.StockMovement;
import com.cts.medichain.entity.Warehouse;
import com.cts.medichain.repository.InventoryRepository;
import com.cts.medichain.repository.StockMovementRepository;
import com.cts.medichain.repository.WarehouseRepository;

@Service
public class StockMovementService {

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    // ✅ ADD THIS
    @Autowired
    private AuditLogService auditLogService;

    // ✅ CORE LOGIC – MOVE STOCK
    @Transactional
    public StockMovement createMovement(StockMovement movement) {

        // 1️⃣ Validate quantity
        if (movement.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be positive");
        }

        // 2️⃣ Validate warehouses
        Warehouse fromWarehouse = warehouseRepository.findById(movement.getFromWarehouseId())
                .orElseThrow(() -> new RuntimeException("Source warehouse not found"));

        Warehouse toWarehouse = warehouseRepository.findById(movement.getToWarehouseId())
                .orElseThrow(() -> new RuntimeException("Destination warehouse not found"));

        // 3️⃣ Find source inventory
        InventoryItem sourceInventory = inventoryRepository
                .findByWarehouse_WarehouseIdAndProductId(
                        fromWarehouse.getWarehouseId(),
                        movement.getProductId()
                )
                .orElseThrow(() -> new RuntimeException("Source inventory not found"));

        // 4️⃣ Check available stock
        if (sourceInventory.getQuantity() < movement.getQuantity()) {
            throw new RuntimeException("Insufficient stock in source warehouse");
        }

        // 5️⃣ Deduct stock from source
        sourceInventory.setQuantity(
                sourceInventory.getQuantity() - movement.getQuantity()
        );
        inventoryRepository.save(sourceInventory);

        // 6️⃣ Find or create destination inventory
        InventoryItem destinationInventory = inventoryRepository
                .findByWarehouse_WarehouseIdAndProductId(
                        toWarehouse.getWarehouseId(),
                        movement.getProductId()
                )
                .orElse(null);

        if (destinationInventory == null) {
            destinationInventory = InventoryItem.builder()
                    .warehouse(toWarehouse)
                    .productId(movement.getProductId())
                    .quantity(movement.getQuantity())
                    .status("AVAILABLE")
                    .build();
        } else {
            destinationInventory.setQuantity(
                    destinationInventory.getQuantity() + movement.getQuantity()
            );
        }

        inventoryRepository.save(destinationInventory);

        // 7️⃣ Save stock movement
        movement.setStatus("COMPLETED");
        StockMovement savedMovement = stockMovementRepository.save(movement);

        // ✅ AUDIT LOG
        auditLogService.logAction(
                "MOVE_STOCK",
                "STOCK_MOVEMENT",
                savedMovement.getMovementId(),
                "Moved productId=" + savedMovement.getProductId()
                        + " from warehouseId=" + fromWarehouse.getWarehouseId()
                        + " to warehouseId=" + toWarehouse.getWarehouseId()
                        + " quantity=" + savedMovement.getQuantity()
        );

        return savedMovement;
    }

    // ✅ LIST MOVEMENTS
    public List<StockMovement> listMovements() {
        return stockMovementRepository.findAll();
    }
}
package com.cts.medichain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.medichain.entity.InventoryItem;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findByWarehouse_WarehouseId(Long warehouseId);
    

    Optional<InventoryItem> findByWarehouse_WarehouseIdAndProductId(
            Long warehouseId,
            Long productId
    );

}
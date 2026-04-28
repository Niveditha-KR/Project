package com.cts.medichain.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cts.medichain.entity.InventoryItem;
import com.cts.medichain.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;
    
    @PreAuthorize("hasAnyRole('ADMIN', 'DEPARTMENT_HEAD')")
    @PostMapping("/create")
    public ResponseEntity<InventoryItem> createInventory(
            @RequestBody InventoryItem inventoryItem) {

        return ResponseEntity.ok(
                inventoryService.createInventory(inventoryItem)
        );
    }

    @PreAuthorize("hasRole('ADMIN', 'DEPARTMENT_HEAD', 'PROCUREMENT')")
    @GetMapping("/list")
    public ResponseEntity<List<InventoryItem>> listInventory(
            @RequestParam Long warehouseId) {

        return ResponseEntity.ok(inventoryService.listInventory(warehouseId));
    }
}
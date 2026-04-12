package com.cts.medichain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.medichain.entity.Warehouse;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
}

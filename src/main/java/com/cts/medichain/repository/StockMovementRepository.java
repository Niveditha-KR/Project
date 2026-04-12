package com.cts.medichain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.medichain.entity.StockMovement;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
}
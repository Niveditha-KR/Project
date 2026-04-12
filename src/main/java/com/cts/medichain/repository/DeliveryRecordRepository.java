package com.cts.medichain.repository;

import com.cts.medichain.entity.DeliveryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryRecordRepository
        extends JpaRepository<DeliveryRecord, Integer> {

    boolean existsByRequestId(Integer requestId);
    List<DeliveryRecord> findByRequestId(Integer requestId);
}
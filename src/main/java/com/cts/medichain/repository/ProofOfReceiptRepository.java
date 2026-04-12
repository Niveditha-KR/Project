package com.cts.medichain.repository;

import com.cts.medichain.entity.ProofOfReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProofOfReceiptRepository
        extends JpaRepository<ProofOfReceipt, Integer> {

    boolean existsByDeliveryId(Integer deliveryId);
    long countByDeliveryId(Integer deliveryId);
}

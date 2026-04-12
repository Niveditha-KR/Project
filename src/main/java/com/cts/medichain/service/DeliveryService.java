package com.cts.medichain.service;

import com.cts.medichain.entity.DeliveryRecord;
import com.cts.medichain.entity.ProofOfReceipt;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.DeliveryRecordRepository;
import com.cts.medichain.repository.ProofOfReceiptRepository;
import com.cts.medichain.repository.DepartmentRequestRepository;
import com.cts.medichain.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeliveryService {

    private final DeliveryRecordRepository deliveryRepo;
    private final ProofOfReceiptRepository proofRepo;

    // 🔴 NEW REPOSITORIES FOR VALIDATION
    private final DepartmentRequestRepository departmentRequestRepo;
    private final DepartmentRepository departmentRepo;

    public DeliveryService(
            DeliveryRecordRepository deliveryRepo,
            ProofOfReceiptRepository proofRepo,
            DepartmentRequestRepository departmentRequestRepo,
            DepartmentRepository departmentRepo) {

        this.deliveryRepo = deliveryRepo;
        this.proofRepo = proofRepo;
        this.departmentRequestRepo = departmentRequestRepo;
        this.departmentRepo = departmentRepo;
    }

    /* ✅ CREATE DELIVERY */
    public void createDelivery(Integer requestId,
                               Integer quantity,
                               String username) {

        if (quantity <= 0) {
            throw new InvalidRequestException("Quantity must be > 0");
        }

        // 🔴 NEW: Validate DepartmentRequest exists
        if (!departmentRequestRepo.existsById(requestId)) {
            throw new InvalidRequestException(
                    "Invalid requestId: Department request not found");
        }

        if (deliveryRepo.existsByRequestId(requestId)) {
            throw new InvalidRequestException(
                    "Delivery already exists for this request");
        }

        DeliveryRecord delivery = DeliveryRecord.builder()
                .requestId(requestId)
                .quantity(quantity)
                .deliveredBy(username)
                .status("DELIVERED")
                .build();

        deliveryRepo.save(delivery);
    }

    /* ✅ LIST DELIVERIES */
    public List<DeliveryRecord> listDeliveries(Integer requestId) {
        return requestId == null
                ? deliveryRepo.findAll()
                : deliveryRepo.findByRequestId(requestId);
    }

    /* ✅ UPLOAD PROOF OF RECEIPT */
    public void uploadProof(Integer deliveryId,
                            Integer departmentId,
                            String fileUri) {

        // 🔴 NEW: Validate DeliveryRecord exists
        DeliveryRecord delivery = deliveryRepo.findById(deliveryId)
                .orElseThrow(() ->
                        new InvalidRequestException("Delivery not found"));

        // 🔴 NEW: Validate Department exists
        if (!departmentRepo.existsById(departmentId)) {
            throw new InvalidRequestException(
                    "Invalid departmentId: Department not found");
        }

        if (!"DELIVERED".equals(delivery.getStatus())) {
            throw new InvalidRequestException(
                    "Proof allowed only for DELIVERED delivery");
        }

        if (proofRepo.existsByDeliveryId(deliveryId)) {
            throw new InvalidRequestException("Proof already uploaded");
        }

        ProofOfReceipt proof = ProofOfReceipt.builder()
                .deliveryId(deliveryId)
                .departmentId(departmentId)
                .fileUri(fileUri)
                .status("RECEIVED")
                .build();

        proofRepo.save(proof);
    }

    /* ✅ CLOSE DELIVERY / REQUEST */
    public void closeRequest(Integer deliveryId) {

        DeliveryRecord delivery = deliveryRepo.findById(deliveryId)
                .orElseThrow(() ->
                        new InvalidRequestException("Delivery not found"));

        if (!"DELIVERED".equals(delivery.getStatus())) {
            throw new InvalidRequestException(
                    "Only DELIVERED deliveries can be closed");
        }

        if (proofRepo.countByDeliveryId(deliveryId) == 0) {
            throw new InvalidRequestException(
                    "Proof of receipt required to close request");
        }

        delivery.setStatus("CLOSED");
        deliveryRepo.save(delivery);
    }
}

package com.cts.medichain.service;

import com.cts.medichain.dto.DepartmentRequestCreateDTO;
import com.cts.medichain.entity.DepartmentRequest;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.DepartmentRepository;
import com.cts.medichain.repository.DepartmentRequestRepository;
import org.springframework.stereotype.Service;

@Service
public class DepartmentRequestService {

    private final DepartmentRequestRepository repository;
    private final DepartmentRepository departmentRepository;

    public DepartmentRequestService(
            DepartmentRequestRepository repository,
            DepartmentRepository departmentRepository) {

        this.repository = repository;
        this.departmentRepository = departmentRepository;
    }

    // ✅ CREATE REQUEST (Doctor / Nurse)
    public void createRequest(DepartmentRequestCreateDTO dto) {

        if (!departmentRepository.existsById(dto.getDepartmentId())) {
            throw new InvalidRequestException("Invalid department");
        }

        if (dto.getQuantity() <= 0) {
            throw new InvalidRequestException("Quantity must be > 0");
        }

        if (dto.getProductIds() == null || dto.getProductIds().isEmpty()) {
            throw new InvalidRequestException("Product list cannot be empty");
        }

        boolean exists =
                repository.existsByDepartmentIdAndStatus(
                        dto.getDepartmentId(), "PENDING");

        if (exists) {
            throw new InvalidRequestException(
                    "Pending request already exists for department");
        }

        String productIdsJson = dto.getProductIds().toString();

        DepartmentRequest request = DepartmentRequest.builder()
                .departmentId(dto.getDepartmentId())
                .productIdsJson(productIdsJson)
                .quantity(dto.getQuantity())
                .status("PENDING")
                .build();

        repository.save(request);
    }

    // ✅ APPROVE REQUEST (Department Head)
    public void approve(Integer requestId, String username) {

        DepartmentRequest request = repository.findById(requestId)
                .orElseThrow(() ->
                        new InvalidRequestException("Request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new InvalidRequestException(
                    "Only PENDING requests can be approved");
        }

        request.setStatus("APPROVED");
        request.setApprovedBy(username);

        repository.save(request);
    }

    // ✅ REJECT REQUEST (Department Head)
    public void reject(Integer requestId, String username) {

        DepartmentRequest request = repository.findById(requestId)
                .orElseThrow(() ->
                        new InvalidRequestException("Request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new InvalidRequestException(
                    "Only PENDING requests can be rejected");
        }

        request.setStatus("REJECTED");
        request.setApprovedBy(username);

        repository.save(request);
    }

    // ✅ VIEW REQUEST
    public DepartmentRequest view(Integer requestId) {

        return repository.findById(requestId)
                .orElseThrow(() ->
                        new InvalidRequestException("Request not found"));
    }
}
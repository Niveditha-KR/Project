package com.cts.medichain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cts.medichain.entity.DepartmentRequest;

public interface DepartmentRequestRepository
        extends JpaRepository<DepartmentRequest, Integer> {

    boolean existsByDepartmentIdAndStatus(Integer departmentId, String status);
}
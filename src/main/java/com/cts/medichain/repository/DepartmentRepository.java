package com.cts.medichain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cts.medichain.entity.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Integer> {

    boolean existsByNameIgnoreCase(String name);
}
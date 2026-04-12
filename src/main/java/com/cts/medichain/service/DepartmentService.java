package com.cts.medichain.service;

import com.cts.medichain.entity.Department;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    public void createDepartment(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidRequestException("Department name is required");
        }

        if (repository.existsByNameIgnoreCase(name.trim())) {
            throw new InvalidRequestException("Department already exists");
        }

        Department department = new Department();
        department.setName(name.trim());
        department.setStatus("ACTIVE");

        repository.save(department);
    }

    public Department getDepartmentById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new InvalidRequestException("Department not found"));
    }

    public List<Department> getAllDepartments() {
        return repository.findAll();
    }
}
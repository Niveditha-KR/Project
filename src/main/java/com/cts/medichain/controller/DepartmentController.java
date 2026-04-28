package com.cts.medichain.controller;

import com.cts.medichain.entity.Department;
import com.cts.medichain.service.DepartmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    // ✅ Only ADMIN can create departments
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public String createDepartment(@RequestBody Department department) {
        service.createDepartment(department.getName());
        return "Department created successfully";
    }

    // ✅ ADMIN and DEPARTMENT_HEAD can view all departments
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    @GetMapping
    public List<Department> getAllDepartments() {
        return service.getAllDepartments();
    }

    // ✅ ADMIN and DEPARTMENT_HEAD can view a department
    @PreAuthorize("hasAnyRole('ADMIN','DEPARTMENT_HEAD')")
    @GetMapping("/{id}")
    public Department getDepartment(@PathVariable Integer id) {
        return service.getDepartmentById(id);
    }
}
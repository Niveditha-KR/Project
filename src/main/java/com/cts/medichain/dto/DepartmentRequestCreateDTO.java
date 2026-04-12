package com.cts.medichain.dto;

import lombok.Data;

import java.util.List;

@Data
public class DepartmentRequestCreateDTO {

    private Integer departmentId;

    // ✅ Flexible product list
    private List<Integer> productIds;

    private Integer quantity;
}
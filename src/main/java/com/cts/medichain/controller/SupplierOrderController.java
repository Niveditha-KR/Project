package com.cts.medichain.controller;
 
import com.cts.medichain.dto.SupplierOrderDTO;
import com.cts.medichain.service.SupplierOrderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
 
@RestController
@RequestMapping("/api/orders")
public class SupplierOrderController {
 
    private final SupplierOrderService orderService;
 
    public SupplierOrderController(SupplierOrderService orderService) {
        this.orderService = orderService;
    }
 
    @PreAuthorize("hasAnyRole('Admin','PROCUREMENT')")
    @GetMapping
    public List<SupplierOrderDTO> listOrders() {
        // ✅ Updated to return List<SupplierOrderDTO>
        return orderService.getAllOrders();
    }
 
    @PreAuthorize("hasAnyRole('Admin', 'PROCUREMENT')")
    @PostMapping
    public SupplierOrderDTO createOrder(@RequestBody SupplierOrderDTO orderDTO) {
        // ✅ Updated to accept and return SupplierOrderDTO
        return orderService.placeOrder(orderDTO);
    }
}
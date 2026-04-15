package com.cts.medichain.service;
 
import com.cts.medichain.dto.SupplierOrderDTO;
import com.cts.medichain.entity.SupplierOrder;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.SupplierOrderRepository;
import com.cts.medichain.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
import java.util.stream.Collectors;
 
@Service
public class SupplierOrderService {
 
    private final SupplierOrderRepository orderRepo;
    private final SupplierRepository supplierRepo;
    private final AuditLogService auditLogService;
 
    public SupplierOrderService(
            SupplierOrderRepository orderRepo,
            SupplierRepository supplierRepo,
            AuditLogService auditLogService) {
        this.orderRepo = orderRepo;
        this.supplierRepo = supplierRepo;
        this.auditLogService = auditLogService;
    }
 
    /**
     * Places a new order using DTO data and records the transaction in the audit log.
     */
    @Transactional
    public SupplierOrderDTO placeOrder(SupplierOrderDTO orderDTO) {
 
        // Validation against the Supplier Repository
        if (!supplierRepo.existsById(orderDTO.getSupplierId())) {
            throw new InvalidRequestException(
                    "Supplier with ID " + orderDTO.getSupplierId() + " does not exist");
        }
 
        if (orderDTO.getQuantity() == null || orderDTO.getQuantity() <= 0) {
            throw new InvalidRequestException("Order quantity must be >= 1");
        }
 
        // Map DTO to Entity
        SupplierOrder order = new SupplierOrder();
        order.setSupplierId(orderDTO.getSupplierId());
        order.setProductIdsJson(orderDTO.getProductIdsJSON());
        order.setQuantity(orderDTO.getQuantity());
        order.setStatus("PLACED");
 
        SupplierOrder savedOrder = orderRepo.save(order);
 
        // ✅ AUDIT LOG ENTRY
        auditLogService.logAction(
                "PLACE_SUPPLIER_ORDER",
                "SUPPLIER_ORDER",
                savedOrder.getOrderId(),
                "Order placed for supplier ID: " + savedOrder.getSupplierId() + " with quantity: " + savedOrder.getQuantity()
        );
 
        return mapToDTO(savedOrder);
    }
 
    /**
     * Retrieves all orders and maps them to DTOs for the frontend.
     */
    public List<SupplierOrderDTO> getAllOrders() {
        return orderRepo.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
 
    /**
     * Helper method to map Entity to DTO
     */
    private SupplierOrderDTO mapToDTO(SupplierOrder order) {
        return new SupplierOrderDTO(
                order.getOrderId(),
                order.getSupplierId(),
                order.getProductIdsJson(),
                order.getQuantity(),
                order.getOrderedAt(),
                order.getStatus()
        );
    }
}
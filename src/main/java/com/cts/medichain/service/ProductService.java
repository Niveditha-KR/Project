package com.cts.medichain.service;
 
import com.cts.medichain.dto.ProductDTO;
import com.cts.medichain.entity.Product;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
 
import java.util.List;
import java.util.stream.Collectors;
 
@Service
public class ProductService {
 
    private final ProductRepository productRepo;
    private final AuditLogService auditLogService;
 
    public ProductService(ProductRepository productRepo,
                          AuditLogService auditLogService) {
        this.productRepo = productRepo;
        this.auditLogService = auditLogService;
    }
 
    /**
     * Retrieves all products and maps them to DTOs for the controller.
     */
    public List<ProductDTO> getAllProducts() {
        return productRepo.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
 
    /**
     * Saves a product after mapping from a DTO and creating an audit log.
     */
    @Transactional
    public ProductDTO saveProduct(ProductDTO productDTO) {
 
        if (productDTO.getPrice() == null || productDTO.getPrice() < 0) {
            throw new InvalidRequestException("Product price must be >= 0");
        }
 
        // Map DTO to Entity for database operation
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setCategory(productDTO.getCategory());
        product.setUnit(productDTO.getUnit());
        product.setPrice(productDTO.getPrice());
        product.setStatus("ACTIVE");
 
        Product savedProduct = productRepo.save(product);
 
        // ✅ AUDIT LOG ENTRY CREATED HERE
        auditLogService.logAction(
                "CREATE_PRODUCT",
                "PRODUCT",
                savedProduct.getProductId(),
                "Product created: " + savedProduct.getName()
        );
 
        // Return the mapped DTO
        return mapToDTO(savedProduct);
    }
 
    // Helper method to map Entity to DTO
    private ProductDTO mapToDTO(Product product) {
        return new ProductDTO(
                product.getProductId(),
                product.getName(),
                product.getCategory(),
                product.getUnit(),
                product.getPrice(),
                product.getStatus()
        );
    }
}
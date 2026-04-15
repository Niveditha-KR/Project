package com.cts.medichain.controller;
 
import com.cts.medichain.dto.ProductDTO;
import com.cts.medichain.service.ProductService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
 
@RestController
@RequestMapping("/api/products")
public class ProductController {
 
    private final ProductService productService;
 
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
 
    @PreAuthorize("hasAnyRole('Admin','WAREHOUSE','DOCTOR')")
    @GetMapping
    public List<ProductDTO> listProducts() {
        // This is already correct since getAllProducts() now returns List<ProductDTO>
        return productService.getAllProducts();
    }
 
    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public ProductDTO createProduct(@RequestBody ProductDTO productDTO) {
        // ✅ CHANGED: Accepting ProductDTO and returning ProductDTO
        return productService.saveProduct(productDTO);
    }
}
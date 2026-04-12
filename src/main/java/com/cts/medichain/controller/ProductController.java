package com.cts.medichain.controller;

import com.cts.medichain.entity.Product;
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
    public List<Product> listProducts() {
        return productService.getAllProducts();
    }

    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }
}
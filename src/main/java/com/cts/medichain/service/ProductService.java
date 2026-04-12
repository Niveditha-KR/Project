package com.cts.medichain.service;

import com.cts.medichain.entity.Product;
import com.cts.medichain.exception.InvalidRequestException;
import com.cts.medichain.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    public Product saveProduct(Product product) {

        if (product.getPrice() == null || product.getPrice() < 0) {
            throw new InvalidRequestException("Product price must be >= 0");
        }

        product.setStatus("ACTIVE");
        return productRepo.save(product);
    }
}

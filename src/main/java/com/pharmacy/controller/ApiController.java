package com.pharmacy.controller;

import com.pharmacy.model.Product;
import com.pharmacy.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ApiController {
    private final ProductRepository productRepo;
    public ApiController(ProductRepository productRepo) { this.productRepo = productRepo; }

    @GetMapping("/products")
    public List<Product> products() { return productRepo.findByActiveTrueOrderByNameAsc(); }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "PHARMACARE", "taskId", "JV-HC-003");
    }
}

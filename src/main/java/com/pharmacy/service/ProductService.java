package com.pharmacy.service;

import com.pharmacy.dto.ProductDto;
import com.pharmacy.model.Category;
import com.pharmacy.model.Product;
import com.pharmacy.model.Supplier;
import com.pharmacy.repository.CategoryRepository;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<Product> findAll(String search, Long categoryId) {
        if (search != null && !search.isBlank()) {
            return productRepository.findByNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(search.trim(), search.trim());
        }
        if (categoryId != null) {
            return productRepository.findByCategoryId(categoryId);
        }
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    @Transactional
    public Product saveFromDto(ProductDto dto) {
        Product product = dto.getId() != null ? findById(dto.getId()) : new Product();
        product.setName(dto.getName());
        product.setGenericName(dto.getGenericName());
        product.setBatchNumber(dto.getBatchNumber());
        product.setExpiryDate(dto.getExpiryDate());
        product.setQuantity(dto.getQuantity() == null ? 0 : dto.getQuantity());
        product.setUnitPrice(dto.getUnitPrice() == null ? BigDecimal.ZERO : dto.getUnitPrice());
        product.setSellingPrice(dto.getSellingPrice() == null ? BigDecimal.ZERO : dto.getSellingPrice());
        product.setReorderLevel(dto.getReorderLevel() == null ? 10 : dto.getReorderLevel());
        product.setActive(dto.getActive() == null ? Boolean.TRUE : dto.getActive());
        product.setDescription(dto.getDescription());

        if (dto.getCategoryId() != null) {
            Category c = categoryRepository.findById(dto.getCategoryId()).orElse(null);
            product.setCategory(c);
        }
        if (dto.getSupplierId() != null) {
            Supplier s = supplierRepository.findById(dto.getSupplierId()).orElse(null);
            product.setSupplier(s);
        }
        return productRepository.save(product);
    }

    @Transactional
    public void discontinue(Long id) {
        Product p = findById(id);
        p.setActive(false);
        productRepository.save(p);
    }

    public List<Product> findLowStock() {
        return productRepository.findLowStockProducts();
    }

    public BigDecimal calculateInventoryValuation() {
        return productRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(p -> p.getUnitPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

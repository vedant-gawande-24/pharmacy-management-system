package com.pharmacy.service;

import com.pharmacy.dto.StockTransactionDto;
import com.pharmacy.model.Product;
import com.pharmacy.model.StockTransaction;
import com.pharmacy.repository.InventoryRepository;
import com.pharmacy.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public InventoryService(ProductRepository productRepository, InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public List<StockTransaction> getAllTransactions() {
        return inventoryRepository.findAllByOrderByTransactionDateDesc();
    }

    @Transactional
    public StockTransaction recordMovement(StockTransactionDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        int delta = dto.getQuantity();
        String type = dto.getTransactionType().toUpperCase();

        if ("SALE_OUT".equals(type) || "PRESCRIPTION_OUT".equals(type) || "EXPIRED_WRITE_OFF".equals(type)) {
            if (product.getQuantity() < delta) {
                throw new IllegalStateException("Insufficient stock for " + product.getName());
            }
            product.setQuantity(product.getQuantity() - delta);
        } else {
            product.setQuantity(product.getQuantity() + delta);
        }
        productRepository.save(product);

        StockTransaction tx = new StockTransaction();
        tx.setProduct(product);
        tx.setTransactionType(type);
        tx.setQuantity(delta);
        tx.setReferenceId(dto.getReferenceId());
        tx.setTransactionDate(LocalDateTime.now());
        tx.setNotes(dto.getNotes());
        return inventoryRepository.save(tx);
    }
}

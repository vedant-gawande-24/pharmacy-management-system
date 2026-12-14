package com.pharmacy.repository;

import com.pharmacy.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(String name, String genericName);
    List<Product> findByCategoryId(Long categoryId);
    List<Product> findByActiveTrueOrderByNameAsc();

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.quantity <= p.reorderLevel")
    List<Product> findLowStockProducts();

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.expiryDate <= :thresholdDate ORDER BY p.expiryDate ASC")
    List<Product> findExpiringOnOrBefore(@Param("thresholdDate") LocalDate thresholdDate);
}

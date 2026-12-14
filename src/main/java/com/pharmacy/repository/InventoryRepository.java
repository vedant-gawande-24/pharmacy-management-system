package com.pharmacy.repository;

import com.pharmacy.model.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryRepository extends JpaRepository<StockTransaction, Long> {
    List<StockTransaction> findAllByOrderByTransactionDateDesc();
    List<StockTransaction> findByProductIdOrderByTransactionDateDesc(Long productId);
}

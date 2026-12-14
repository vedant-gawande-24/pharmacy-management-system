package com.pharmacy.repository;
import com.pharmacy.model.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {
    List<StockTransaction> findAllByOrderByTransactionDateDesc();
}

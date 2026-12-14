package com.pharmacy.repository;

import com.pharmacy.model.ExpiryAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExpiryAlertRepository extends JpaRepository<ExpiryAlert, Long> {
    List<ExpiryAlert> findByActiveTrueOrderByAlertDateDesc();
    Optional<ExpiryAlert> findByProductIdAndAlertTypeAndActiveTrue(Long productId, String alertType);
}

package com.pharmacy.util;

import com.pharmacy.model.Product;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class StockUtils {

    private StockUtils() {}

    public static InventoryStatus resolveStatus(Product product) {
        if (product == null) {
            return InventoryStatus.OUT_OF_STOCK;
        }
        if (Boolean.FALSE.equals(product.getActive())) {
            return InventoryStatus.DISCONTINUED;
        }
        if (product.getExpiryDate() != null && product.getExpiryDate().isBefore(LocalDate.now())) {
            return InventoryStatus.EXPIRED;
        }
        int qty = product.getQuantity() == null ? 0 : product.getQuantity();
        int reorder = product.getReorderLevel() == null ? 10 : product.getReorderLevel();
        if (qty <= 0) {
            return InventoryStatus.OUT_OF_STOCK;
        }
        if (qty <= reorder) {
            return InventoryStatus.LOW_STOCK;
        }
        return InventoryStatus.IN_STOCK;
    }

    public static String resolveExpirySeverity(LocalDate expiryDate) {
        if (expiryDate == null) return "NONE";
        long days = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        if (days < 0) return "EXPIRED";
        if (days <= 7) return "CRITICAL_7_DAYS";
        if (days <= 15) return "WARNING_15_DAYS";
        if (days <= 30) return "NOTICE_30_DAYS";
        return "SAFE";
    }
}

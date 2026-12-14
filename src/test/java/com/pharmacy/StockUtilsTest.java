package com.pharmacy;

import com.pharmacy.model.Product;
import com.pharmacy.util.InventoryStatus;
import com.pharmacy.util.StockUtils;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StockUtilsTest {

    @Test
    void resolvesInventoryStatusesAccurately() {
        Product p = new Product();
        p.setActive(true);
        p.setReorderLevel(10);
        p.setExpiryDate(LocalDate.now().plusDays(90));
        p.setQuantity(25);
        assertEquals(InventoryStatus.IN_STOCK, StockUtils.resolveStatus(p));

        p.setQuantity(8);
        assertEquals(InventoryStatus.LOW_STOCK, StockUtils.resolveStatus(p));

        p.setQuantity(0);
        assertEquals(InventoryStatus.OUT_OF_STOCK, StockUtils.resolveStatus(p));

        p.setQuantity(20);
        p.setExpiryDate(LocalDate.now().minusDays(1));
        assertEquals(InventoryStatus.EXPIRED, StockUtils.resolveStatus(p));

        p.setActive(false);
        assertEquals(InventoryStatus.DISCONTINUED, StockUtils.resolveStatus(p));
    }

    @Test
    void resolvesExpiryAlertThresholds() {
        assertEquals("EXPIRED", StockUtils.resolveExpirySeverity(LocalDate.now().minusDays(2)));
        assertEquals("CRITICAL_7_DAYS", StockUtils.resolveExpirySeverity(LocalDate.now().plusDays(5)));
        assertEquals("WARNING_15_DAYS", StockUtils.resolveExpirySeverity(LocalDate.now().plusDays(12)));
        assertEquals("NOTICE_30_DAYS", StockUtils.resolveExpirySeverity(LocalDate.now().plusDays(25)));
        assertEquals("SAFE", StockUtils.resolveExpirySeverity(LocalDate.now().plusDays(60)));
    }
}

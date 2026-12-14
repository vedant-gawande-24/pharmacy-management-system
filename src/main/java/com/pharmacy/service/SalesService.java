package com.pharmacy.service;

import com.pharmacy.config.AppConfig;
import com.pharmacy.dto.SaleDto;
import com.pharmacy.dto.StockTransactionDto;
import com.pharmacy.model.Product;
import com.pharmacy.model.Sale;
import com.pharmacy.model.SaleItem;
import com.pharmacy.model.User;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class SalesService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final AppConfig appConfig;

    public SalesService(SaleRepository saleRepository,
                        ProductRepository productRepository,
                        InventoryService inventoryService,
                        AppConfig appConfig) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
        this.appConfig = appConfig;
    }

    public List<Sale> findAll() {
        return saleRepository.findAllByOrderBySaleDateDesc();
    }

    public Sale findById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + id));
    }

    @Transactional
    public Sale processSale(SaleDto dto, User cashier) {
        if (dto.getProductIds() == null || dto.getProductIds().isEmpty()) {
            throw new IllegalArgumentException("At least one product is required to complete a sale.");
        }

        Sale sale = new Sale();
        sale.setUser(cashier);
        sale.setCustomerName(dto.getCustomerName() == null || dto.getCustomerName().isBlank() ? "Walk-in Customer" : dto.getCustomerName());
        sale.setPaymentMethod(dto.getPaymentMethod() == null ? "CASH" : dto.getPaymentMethod());
        sale.setSaleDate(LocalDateTime.now());
        sale.setInvoiceNumber("INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        sale.setStatus("COMPLETED");

        BigDecimal subtotal = BigDecimal.ZERO;
        for (int i = 0; i < dto.getProductIds().size(); i++) {
            Long productId = dto.getProductIds().get(i);
            Integer qty = dto.getQuantities().get(i);
            if (productId == null || qty == null || qty <= 0) continue;

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
            if (product.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalStateException("Cannot sell expired medicine: " + product.getName());
            }
            if (product.getQuantity() < qty) {
                throw new IllegalStateException("Insufficient stock for " + product.getName());
            }

            BigDecimal lineTotal = product.getSellingPrice().multiply(BigDecimal.valueOf(qty));
            subtotal = subtotal.add(lineTotal);

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setProduct(product);
            item.setQuantity(qty);
            item.setUnitPrice(product.getSellingPrice());
            item.setTotalPrice(lineTotal);
            item.setBatchNumber(product.getBatchNumber());
            item.setExpiryDate(product.getExpiryDate());
            sale.getItems().add(item);

            StockTransactionDto tx = new StockTransactionDto();
            tx.setProductId(product.getId());
            tx.setTransactionType("SALE_OUT");
            tx.setQuantity(qty);
            tx.setReferenceId(sale.getInvoiceNumber());
            tx.setNotes("POS Sale to " + sale.getCustomerName());
            inventoryService.recordMovement(tx);
        }

        BigDecimal discount = dto.getDiscount() == null ? BigDecimal.ZERO : dto.getDiscount().max(BigDecimal.ZERO);
        BigDecimal taxable = subtotal.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal tax = taxable.multiply(BigDecimal.valueOf(appConfig.getTaxPercentage()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = taxable.add(tax);

        sale.setTotalAmount(subtotal);
        sale.setDiscount(discount);
        sale.setTax(tax);
        sale.setGrandTotal(grandTotal);
        return saleRepository.save(sale);
    }

    public BigDecimal getTodayRevenue() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return saleRepository.findBySaleDateBetweenOrderBySaleDateDesc(start, end).stream()
                .map(Sale::getGrandTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

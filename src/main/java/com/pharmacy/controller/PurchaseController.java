package com.pharmacy.controller;

import com.pharmacy.dto.StockTransactionDto;
import com.pharmacy.model.Product;
import com.pharmacy.model.Purchase;
import com.pharmacy.model.PurchaseItem;
import com.pharmacy.model.Supplier;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.repository.PurchaseRepository;
import com.pharmacy.service.InventoryService;
import com.pharmacy.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Controller
@RequestMapping("/purchases")
public class PurchaseController {

    private final PurchaseRepository purchaseRepository;
    private final SupplierService supplierService;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    public PurchaseController(PurchaseRepository purchaseRepository,
                              SupplierService supplierService,
                              ProductRepository productRepository,
                              InventoryService inventoryService) {
        this.purchaseRepository = purchaseRepository;
        this.supplierService = supplierService;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("purchases", purchaseRepository.findAllByOrderByPurchaseDateDesc());
        return "purchases/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("suppliers", supplierService.findActive());
        model.addAttribute("products", productRepository.findByActiveTrueOrderByNameAsc());
        return "purchases/create";
    }

    @PostMapping("/save")
    @Transactional
    public String save(@RequestParam Long supplierId,
                       @RequestParam Long productId,
                       @RequestParam Integer quantity,
                       @RequestParam BigDecimal unitPrice,
                       @RequestParam(required = false) String batchNumber,
                       @RequestParam(required = false) String notes) {
        Supplier supplier = supplierService.findById(supplierId);
        Product product = productRepository.findById(productId).orElseThrow();

        Purchase purchase = new Purchase();
        purchase.setSupplier(supplier);
        purchase.setPurchaseDate(LocalDate.now());
        purchase.setInvoiceNumber("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        purchase.setStatus("RECEIVED");
        purchase.setNotes(notes);

        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));
        purchase.setTotalAmount(total);

        PurchaseItem item = new PurchaseItem();
        item.setPurchase(purchase);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setTotalPrice(total);
        item.setBatchNumber(batchNumber != null && !batchNumber.isBlank() ? batchNumber : product.getBatchNumber());
        item.setExpiryDate(product.getExpiryDate());
        purchase.getItems().add(item);

        purchaseRepository.save(purchase);

        StockTransactionDto tx = new StockTransactionDto();
        tx.setProductId(product.getId());
        tx.setTransactionType("PURCHASE_IN");
        tx.setQuantity(quantity);
        tx.setReferenceId(purchase.getInvoiceNumber());
        tx.setNotes("Purchase order from " + supplier.getName());
        inventoryService.recordMovement(tx);

        return "redirect:/purchases";
    }
}

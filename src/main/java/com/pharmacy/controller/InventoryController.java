package com.pharmacy.controller;

import com.pharmacy.dto.StockTransactionDto;
import com.pharmacy.service.ExpiryAlertService;
import com.pharmacy.service.InventoryService;
import com.pharmacy.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final ProductService productService;
    private final InventoryService inventoryService;
    private final ExpiryAlertService expiryAlertService;

    public InventoryController(ProductService productService,
                               InventoryService inventoryService,
                               ExpiryAlertService expiryAlertService) {
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.expiryAlertService = expiryAlertService;
    }

    @GetMapping
    public String stock(Model model) {
        model.addAttribute("products", productService.findAll(null, null));
        model.addAttribute("lowStock", productService.findLowStock());
        model.addAttribute("valuation", productService.calculateInventoryValuation());
        model.addAttribute("txDto", new StockTransactionDto());
        return "inventory/stock";
    }

    @PostMapping("/adjust")
    public String adjustStock(@ModelAttribute StockTransactionDto txDto) {
        inventoryService.recordMovement(txDto);
        return "redirect:/inventory";
    }

    @GetMapping("/transactions")
    public String transactions(Model model) {
        model.addAttribute("transactions", inventoryService.getAllTransactions());
        return "inventory/transactions";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        model.addAttribute("alerts", expiryAlertService.getActiveAlerts());
        return "inventory/alerts";
    }

    @PostMapping("/alerts/scan")
    public String triggerScan() {
        expiryAlertService.scanAndGenerateAlerts();
        return "redirect:/inventory/alerts";
    }

    @PostMapping("/alerts/{id}/dismiss")
    public String dismiss(@PathVariable Long id) {
        expiryAlertService.dismissAlert(id);
        return "redirect:/inventory/alerts";
    }
}

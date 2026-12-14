package com.pharmacy.controller;

import com.pharmacy.config.AppConfig;
import com.pharmacy.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {

    private final ProductService productService;
    private final SalesService salesService;
    private final PrescriptionService prescriptionService;
    private final ExpiryAlertService expiryAlertService;
    private final UserService userService;
    private final AppConfig appConfig;

    public AdminController(ProductService productService,
                           SalesService salesService,
                           PrescriptionService prescriptionService,
                           ExpiryAlertService expiryAlertService,
                           UserService userService,
                           AppConfig appConfig) {
        this.productService = productService;
        this.salesService = salesService;
        this.prescriptionService = prescriptionService;
        this.expiryAlertService = expiryAlertService;
        this.userService = userService;
        this.appConfig = appConfig;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productService.findAll(null, null).size());
        model.addAttribute("lowStockCount", productService.findLowStock().size());
        model.addAttribute("activeAlertsCount", expiryAlertService.getActiveAlerts().size());
        model.addAttribute("todayRevenue", salesService.getTodayRevenue());
        model.addAttribute("inventoryValuation", productService.calculateInventoryValuation());
        model.addAttribute("recentSales", salesService.findAll().stream().limit(5).toList());
        model.addAttribute("recentPrescriptions", prescriptionService.findAll().stream().limit(5).toList());
        model.addAttribute("currency", appConfig.getCurrency());
        return "dashboard/index";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("usersCount", userService.findAll().size());
        model.addAttribute("valuation", productService.calculateInventoryValuation());
        model.addAttribute("todayRevenue", salesService.getTodayRevenue());
        model.addAttribute("alertsCount", expiryAlertService.getActiveAlerts().size());
        model.addAttribute("currency", appConfig.getCurrency());
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String updateRole(@PathVariable Long id, @RequestParam String role) {
        userService.updateRole(id, role);
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/reports")
    public String reports(Model model) {
        model.addAttribute("sales", salesService.findAll());
        model.addAttribute("lowStock", productService.findLowStock());
        model.addAttribute("alerts", expiryAlertService.getActiveAlerts());
        model.addAttribute("valuation", productService.calculateInventoryValuation());
        model.addAttribute("currency", appConfig.getCurrency());
        return "admin/reports";
    }
}

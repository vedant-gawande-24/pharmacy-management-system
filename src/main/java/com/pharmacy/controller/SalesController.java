package com.pharmacy.controller;

import com.pharmacy.config.AppConfig;
import com.pharmacy.dto.SaleDto;
import com.pharmacy.model.Sale;
import com.pharmacy.model.User;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.service.InvoicePdfService;
import com.pharmacy.service.SalesService;
import com.pharmacy.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/sales")
public class SalesController {

    private final SalesService salesService;
    private final ProductRepository productRepository;
    private final InvoicePdfService invoicePdfService;
    private final UserService userService;
    private final AppConfig appConfig;

    public SalesController(SalesService salesService,
                           ProductRepository productRepository,
                           InvoicePdfService invoicePdfService,
                           UserService userService,
                           AppConfig appConfig) {
        this.salesService = salesService;
        this.productRepository = productRepository;
        this.invoicePdfService = invoicePdfService;
        this.userService = userService;
        this.appConfig = appConfig;
    }

    @GetMapping("/pos")
    public String pos(Model model) {
        model.addAttribute("products", productRepository.findByActiveTrueOrderByNameAsc());
        model.addAttribute("saleDto", new SaleDto());
        model.addAttribute("taxPercentage", appConfig.getTaxPercentage());
        model.addAttribute("currency", appConfig.getCurrency());
        return "sales/pos";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute SaleDto saleDto, Authentication auth) {
        User cashier = auth != null ? userService.findByEmail(auth.getName()).orElse(null) : null;
        Sale sale = salesService.processSale(saleDto, cashier);
        return "redirect:/sales/invoice/" + sale.getId();
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("sales", salesService.findAll());
        model.addAttribute("currency", appConfig.getCurrency());
        return "sales/history";
    }

    @GetMapping("/invoice/{id}")
    public String invoice(@PathVariable Long id, Model model) {
        model.addAttribute("sale", salesService.findById(id));
        model.addAttribute("currency", appConfig.getCurrency());
        return "sales/invoice";
    }

    @GetMapping("/{id}/invoice/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long id) {
        Sale sale = salesService.findById(id);
        byte[] pdf = invoicePdfService.generateInvoicePdf(sale);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + sale.getInvoiceNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}

package com.pharmacy.controller;

import com.pharmacy.dto.PrescriptionDto;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.service.CustomerService;
import com.pharmacy.service.PrescriptionService;
import com.pharmacy.util.PrescriptionStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final CustomerService customerService;
    private final ProductRepository productRepository;

    public PrescriptionController(PrescriptionService prescriptionService,
                                  CustomerService customerService,
                                  ProductRepository productRepository) {
        this.prescriptionService = prescriptionService;
        this.customerService = customerService;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("prescriptions", prescriptionService.findAll());
        return "prescriptions/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("prescriptionDto", new PrescriptionDto());
        model.addAttribute("customers", customerService.findAll());
        return "prescriptions/create";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute PrescriptionDto dto) {
        prescriptionService.create(dto);
        return "redirect:/prescriptions";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", prescriptionService.findById(id));
        return "prescriptions/detail";
    }

    @GetMapping("/fill/{id}")
    public String fillForm(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", prescriptionService.findById(id));
        model.addAttribute("products", productRepository.findByActiveTrueOrderByNameAsc());
        model.addAttribute("statuses", PrescriptionStatus.values());
        return "prescriptions/fill";
    }

    @PostMapping("/fill/{id}")
    public String fill(@PathVariable Long id,
                       @RequestParam(required = false) Long productId,
                       @RequestParam(required = false) Integer quantity,
                       @RequestParam PrescriptionStatus status,
                       @RequestParam(required = false) String notes) {
        prescriptionService.fillPrescription(id, productId, quantity, status, notes);
        return "redirect:/prescriptions/" + id;
    }
}

package com.pharmacy.controller;

import com.pharmacy.model.Customer;
import com.pharmacy.repository.PrescriptionRepository;
import com.pharmacy.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final PrescriptionRepository prescriptionRepository;

    public CustomerController(CustomerService customerService, PrescriptionRepository prescriptionRepository) {
        this.customerService = customerService;
        this.prescriptionRepository = prescriptionRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", customerService.findAll());
        return "customers/list";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Customer customer) {
        customerService.save(customer);
        return "redirect:/customers";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        model.addAttribute("prescriptions", prescriptionRepository.findByPatientIdOrderByPrescriptionDateDesc(id));
        return "customers/detail";
    }
}

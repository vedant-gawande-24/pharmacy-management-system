package com.pharmacy.controller;

import com.pharmacy.dto.ProductDto;
import com.pharmacy.model.Product;
import com.pharmacy.repository.CategoryRepository;
import com.pharmacy.service.ProductService;
import com.pharmacy.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final SupplierService supplierService;

    public ProductController(ProductService productService,
                             CategoryRepository categoryRepository,
                             SupplierService supplierService) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
        this.supplierService = supplierService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) Long categoryId,
                       Model model) {
        model.addAttribute("products", productService.findAll(search, categoryId));
        model.addAttribute("categories", categoryRepository.findByActiveTrueOrderByNameAsc());
        model.addAttribute("search", search);
        model.addAttribute("selectedCategoryId", categoryId);
        return "products/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("productDto", new ProductDto());
        model.addAttribute("categories", categoryRepository.findByActiveTrueOrderByNameAsc());
        model.addAttribute("suppliers", supplierService.findActive());
        return "products/add";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute ProductDto productDto) {
        productService.saveFromDto(productDto);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Product p = productService.findById(id);
        ProductDto dto = new ProductDto();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setGenericName(p.getGenericName());
        dto.setBatchNumber(p.getBatchNumber());
        dto.setExpiryDate(p.getExpiryDate());
        dto.setQuantity(p.getQuantity());
        dto.setUnitPrice(p.getUnitPrice());
        dto.setSellingPrice(p.getSellingPrice());
        dto.setReorderLevel(p.getReorderLevel());
        dto.setActive(p.getActive());
        dto.setDescription(p.getDescription());
        if (p.getCategory() != null) dto.setCategoryId(p.getCategory().getId());
        if (p.getSupplier() != null) dto.setSupplierId(p.getSupplier().getId());

        model.addAttribute("productDto", dto);
        model.addAttribute("categories", categoryRepository.findByActiveTrueOrderByNameAsc());
        model.addAttribute("suppliers", supplierService.findActive());
        return "products/edit";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "products/detail";
    }

    @PostMapping("/delete/{id}")
    public String discontinue(@PathVariable Long id) {
        productService.discontinue(id);
        return "redirect:/products";
    }
}

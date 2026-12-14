package com.pharmacy.service;

import com.pharmacy.model.Supplier;
import com.pharmacy.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> findAll() { return supplierRepository.findAll(); }
    public List<Supplier> findActive() { return supplierRepository.findByActiveTrueOrderByNameAsc(); }
    public Supplier findById(Long id) { return supplierRepository.findById(id).orElseThrow(); }

    @Transactional
    public Supplier save(Supplier supplier) { return supplierRepository.save(supplier); }
}

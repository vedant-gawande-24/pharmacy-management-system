package com.pharmacy.service;

import com.pharmacy.dto.PrescriptionDto;
import com.pharmacy.dto.StockTransactionDto;
import com.pharmacy.model.Customer;
import com.pharmacy.model.Prescription;
import com.pharmacy.repository.CustomerRepository;
import com.pharmacy.repository.PrescriptionRepository;
import com.pharmacy.util.PrescriptionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final CustomerRepository customerRepository;
    private final InventoryService inventoryService;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                               CustomerRepository customerRepository,
                               InventoryService inventoryService) {
        this.prescriptionRepository = prescriptionRepository;
        this.customerRepository = customerRepository;
        this.inventoryService = inventoryService;
    }

    public List<Prescription> findAll() {
        return prescriptionRepository.findAllByOrderByPrescriptionDateDesc();
    }

    public Prescription findById(Long id) {
        return prescriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + id));
    }

    @Transactional
    public Prescription create(PrescriptionDto dto) {
        Prescription rx = new Prescription();
        rx.setPatientName(dto.getPatientName());
        rx.setPatientAge(dto.getPatientAge());
        rx.setGender(dto.getGender());
        rx.setDoctorName(dto.getDoctorName());
        rx.setPrescriptionDate(dto.getPrescriptionDate() != null ? dto.getPrescriptionDate() : LocalDate.now());
        rx.setMedications(dto.getMedications());
        rx.setInstructions(dto.getInstructions());
        rx.setStatus(PrescriptionStatus.PENDING);
        if (dto.getPatientId() != null) {
            Customer patient = customerRepository.findById(dto.getPatientId()).orElse(null);
            rx.setPatient(patient);
        }
        return prescriptionRepository.save(rx);
    }

    @Transactional
    public Prescription fillPrescription(Long prescriptionId, Long productId, Integer quantity, PrescriptionStatus targetStatus, String pharmacistNotes) {
        Prescription rx = findById(prescriptionId);
        if (productId != null && quantity != null && quantity > 0) {
            StockTransactionDto tx = new StockTransactionDto();
            tx.setProductId(productId);
            tx.setTransactionType("PRESCRIPTION_OUT");
            tx.setQuantity(quantity);
            tx.setReferenceId("RX-" + rx.getId());
            tx.setNotes("Dispensed for " + rx.getPatientName() + " (Dr. " + rx.getDoctorName() + "). " + (pharmacistNotes != null ? pharmacistNotes : ""));
            inventoryService.recordMovement(tx);
        }
        rx.setStatus(targetStatus != null ? targetStatus : PrescriptionStatus.FILLED);
        return prescriptionRepository.save(rx);
    }
}

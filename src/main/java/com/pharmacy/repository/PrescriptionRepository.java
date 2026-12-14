package com.pharmacy.repository;

import com.pharmacy.model.Prescription;
import com.pharmacy.util.PrescriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findAllByOrderByPrescriptionDateDesc();
    List<Prescription> findByStatusOrderByPrescriptionDateDesc(PrescriptionStatus status);
    List<Prescription> findByPatientIdOrderByPrescriptionDateDesc(Long patientId);
}

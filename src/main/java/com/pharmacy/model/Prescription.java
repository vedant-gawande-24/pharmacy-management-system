package com.pharmacy.model;

import com.pharmacy.util.PrescriptionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "patient_name", nullable = false, length = 120)
    private String patientName;

    @Column(name = "patient_age")
    private Integer patientAge;

    @Column(length = 20)
    private String gender;

    @NotBlank
    @Column(name = "doctor_name", nullable = false, length = 120)
    private String doctorName;

    @Column(name = "prescription_date", nullable = false)
    private LocalDate prescriptionDate = LocalDate.now();

    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String medications;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PrescriptionStatus status = PrescriptionStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Customer patient;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public Integer getPatientAge() { return patientAge; }
    public void setPatientAge(Integer patientAge) { this.patientAge = patientAge; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate; }
    public String getMedications() { return medications; }
    public void setMedications(String medications) { this.medications = medications; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus status) { this.status = status; }
    public Customer getPatient() { return patient; }
    public void setPatient(Customer patient) { this.patient = patient; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}

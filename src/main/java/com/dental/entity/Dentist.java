package com.dental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dentists")
public class Dentist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Column(name = "license_number")
    private String licenseNumber;

    @Column(name = "specialization")
    private String specialization;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "qualification")
    private String qualification;

    @Column(name = "consultation_fee")
    private Double consultationFee;

    @Column(name = "is_available")
    private Boolean isAvailable = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "dentist", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Appointment> appointments = new ArrayList<>();

    @OneToMany(mappedBy = "dentist", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Treatment> treatments = new ArrayList<>();

    @OneToMany(mappedBy = "dentist", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DentistAvailability> availabilities = new ArrayList<>();

    // Constructors
    public Dentist() {}

    public Dentist(User user) {
        this.user = user;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public Double getConsultationFee() { return consultationFee; }

    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }

    public List<Treatment> getTreatments() { return treatments; }
    public void setTreatments(List<Treatment> treatments) { this.treatments = treatments; }

    public List<DentistAvailability> getAvailabilities() { return availabilities; }
    public void setAvailabilities(List<DentistAvailability> availabilities) { this.availabilities = availabilities; }
    
    // Business Logic Methods
    public String getFullName() {
        return user != null ? user.getFullName() : "";
    }
    
    public String getEmail() {
        return user != null ? user.getEmail() : "";
    }
    
    public String getPhone() {
        return user != null ? user.getPhone() : "";
    }
    
    public boolean isAvailable() {
        return isAvailable != null && isAvailable;
    }
    
    public void makeAvailable() {
        this.isAvailable = true;
    }
    
    public void makeUnavailable() {
        this.isAvailable = false;
    }
    
    public void updateProfessionalInfo(String licenseNumber, String specialization, 
                                     Integer experienceYears, String qualification) {
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.qualification = qualification;
    }
    
    public void setConsultationFee(Double consultationFee) { 
        this.consultationFee = consultationFee; 
    }
    
    public void updateConsultationFee(Double fee) {
        if (fee != null && fee > 0) {
            this.consultationFee = fee;
        }
    }
    
    public boolean isExperienced() {
        return experienceYears != null && experienceYears >= 5;
    }
    
    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
    }
    
    public void addTreatment(Treatment treatment) {
        this.treatments.add(treatment);
    }
}

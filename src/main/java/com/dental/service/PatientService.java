package com.dental.service;

import com.dental.entity.Patient;
import com.dental.entity.User;
import com.dental.entity.Appointment;
import com.dental.entity.Treatment;
import com.dental.repository.PatientRepository;
import com.dental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // Constructor injection for better dependency management
    @Autowired
    public PatientService(PatientRepository patientRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    public Optional<Patient> getPatientByUserId(Long userId) {
        return patientRepository.findByUserId(userId);
    }

    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    public Patient createPatientProfile(Long userId) {
        User user = findUserById(userId);
        Patient patient = new Patient(user);
        return savePatient(patient);
    }
    
    // Helper method to find user or throw exception
    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    public Patient updatePatient(Long id, Patient patientDetails) {
        Patient patient = findPatientById(id);
        updatePatientDetails(patient, patientDetails);
        return savePatient(patient);
    }
    
    // Helper method to find patient or throw exception
    private Patient findPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));
    }
    
    // Simple method to update patient details
    private void updatePatientDetails(Patient patient, Patient details) {
        patient.setDateOfBirth(details.getDateOfBirth());
        patient.setEmergencyContact(details.getEmergencyContact());
        patient.setEmergencyPhone(details.getEmergencyPhone());
        patient.setMedicalHistory(details.getMedicalHistory());
        patient.setAllergies(details.getAllergies());
        patient.setInsuranceProvider(details.getInsuranceProvider());
        patient.setInsuranceNumber(details.getInsuranceNumber());
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }

    public List<Patient> searchPatients(String name) {
        return patientRepository.findByNameContaining(name);
    }

    public Optional<Patient> getPatientByPhone(String phone) {
        return patientRepository.findByPhone(phone);
    }

    public Optional<Patient> getPatientByEmail(String email) {
        return patientRepository.findByEmail(email);
    }

    public List<Appointment> getPatientAppointments(Long patientId) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        return patient.map(Patient::getAppointments).orElse(List.of());
    }

    public List<Treatment> getPatientTreatments(Long patientId) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        return patient.map(Patient::getTreatments).orElse(List.of());
    }
}

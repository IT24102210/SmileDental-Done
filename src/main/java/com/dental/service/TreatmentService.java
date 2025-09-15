package com.dental.service;

import com.dental.entity.Treatment;
import com.dental.entity.Patient;
import com.dental.entity.Dentist;
import com.dental.entity.Treatment.TreatmentStatus;
import com.dental.repository.TreatmentRepository;
import com.dental.repository.PatientRepository;
import com.dental.repository.DentistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TreatmentService {

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DentistRepository dentistRepository;

    public List<Treatment> getAllTreatments() {
        return treatmentRepository.findAll();
    }

    public Optional<Treatment> getTreatmentById(Long id) {
        return treatmentRepository.findById(id);
    }

    public List<Treatment> getTreatmentsByPatient(Long patientId) {
        return treatmentRepository.findByPatientId(patientId);
    }

    public List<Treatment> getTreatmentsByDentist(Long dentistId) {
        return treatmentRepository.findByDentistId(dentistId);
    }

    public List<Treatment> getPatientTreatmentHistory(Long patientId) {
        return treatmentRepository.findByPatientIdOrderByDateDesc(patientId);
    }

    public Treatment createTreatment(Long patientId, Long dentistId, String treatmentName, String description) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        Optional<Dentist> dentist = dentistRepository.findById(dentistId);

        if (patient.isPresent() && dentist.isPresent()) {
            Treatment treatment = new Treatment(patient.get(), dentist.get(), treatmentName, description);
            return treatmentRepository.save(treatment);
        }
        throw new RuntimeException("Patient or Dentist not found");
    }

    public Treatment updateTreatment(Long id, Treatment treatmentDetails) {
        Optional<Treatment> treatmentOpt = treatmentRepository.findById(id);
        if (treatmentOpt.isPresent()) {
            Treatment treatment = treatmentOpt.get();
            treatment.setTreatmentName(treatmentDetails.getTreatmentName());
            treatment.setDescription(treatmentDetails.getDescription());
            treatment.setToothNumber(treatmentDetails.getToothNumber());
            treatment.setCost(treatmentDetails.getCost());
            treatment.setStatus(treatmentDetails.getStatus());
            treatment.setNotes(treatmentDetails.getNotes());
            treatment.setFollowUpRequired(treatmentDetails.getFollowUpRequired());
            treatment.setFollowUpDate(treatmentDetails.getFollowUpDate());
            return treatmentRepository.save(treatment);
        }
        throw new RuntimeException("Treatment not found with id: " + id);
    }

    public Treatment updateTreatmentStatus(Long id, TreatmentStatus status) {
        Optional<Treatment> treatmentOpt = treatmentRepository.findById(id);
        if (treatmentOpt.isPresent()) {
            Treatment treatment = treatmentOpt.get();
            treatment.setStatus(status);
            return treatmentRepository.save(treatment);
        }
        throw new RuntimeException("Treatment not found with id: " + id);
    }

    public void deleteTreatment(Long id) {
        treatmentRepository.deleteById(id);
    }

    public List<Treatment> getTreatmentsRequiringFollowUp() {
        return treatmentRepository.findTreatmentsRequiringFollowUp(LocalDateTime.now());
    }

    public List<Treatment> getTreatmentsByStatus(TreatmentStatus status) {
        return treatmentRepository.findByStatus(status);
    }
}

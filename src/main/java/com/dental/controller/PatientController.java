package com.dental.controller;

import com.dental.entity.Patient;
import com.dental.entity.Appointment;
import com.dental.entity.Treatment;
import com.dental.service.PatientService;
import com.dental.service.AppointmentService;
import com.dental.service.TreatmentService;
import com.dental.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/patient")
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final TreatmentService treatmentService;

    // Constructor injection for better dependency management
    @Autowired
    public PatientController(PatientService patientService, 
                           AppointmentService appointmentService,
                           TreatmentService treatmentService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.treatmentService = treatmentService;
    }

    @GetMapping("/profile")
    public ResponseEntity<Patient> getProfile(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseGet(() -> patientService.createPatientProfile(userId));
        
        return ResponseEntity.ok(patient);
    }

    @PutMapping("/profile")
    public ResponseEntity<Patient> updateProfile(@RequestBody Patient patientDetails, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        Patient updatedPatient = patientService.updatePatient(patient.getId(), patientDetails);
        return ResponseEntity.ok(updatedPatient);
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getMyAppointments(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient.getId());
        return ResponseEntity.ok(appointments);
    }

    @PostMapping("/appointments")
    public ResponseEntity<Appointment> bookAppointment(
            @RequestParam Long dentistId,
            @RequestParam String appointmentDate,
            @RequestParam String reason,
            Authentication authentication) {
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        LocalDateTime dateTime = LocalDateTime.parse(appointmentDate);
        Appointment appointment = appointmentService.createAppointment(
                patient.getId(), dentistId, dateTime, reason);
        return ResponseEntity.ok(appointment);
    }

    @PutMapping("/appointments/{appointmentId}/cancel")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long appointmentId, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        Appointment appointment = appointmentService.getAppointmentById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Unauthorized access to appointment");
        }
        
        appointmentService.cancelAppointment(appointmentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/treatments")
    public ResponseEntity<List<Treatment>> getMyTreatments(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        List<Treatment> treatments = treatmentService.getTreatmentsByPatient(patient.getId());
        return ResponseEntity.ok(treatments);
    }

    @GetMapping("/dental-history")
    public ResponseEntity<List<Treatment>> getDentalHistory(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        List<Treatment> treatments = treatmentService.getPatientTreatmentHistory(patient.getId());
        return ResponseEntity.ok(treatments);
    }

    @GetMapping("/available-slots")
    public ResponseEntity<List<LocalDateTime>> getAvailableSlots(
            @RequestParam Long dentistId,
            @RequestParam String date) {
        
        LocalDateTime requestedDate = LocalDateTime.parse(date);
        List<LocalDateTime> availableSlots = appointmentService.getAvailableSlots(dentistId, requestedDate);
        return ResponseEntity.ok(availableSlots);
    }
}

package com.dental.controller;

import com.dental.entity.Patient;
import com.dental.entity.Appointment;
import com.dental.entity.Treatment;
import com.dental.dto.AppointmentDTO;
import com.dental.mapper.AppointmentMapper;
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
    private final com.dental.service.DentistService dentistService;

    // Constructor injection for better dependency management
    @Autowired
    public PatientController(PatientService patientService, 
                           AppointmentService appointmentService,
                           TreatmentService treatmentService,
                           com.dental.service.DentistService dentistService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.treatmentService = treatmentService;
        this.dentistService = dentistService;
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
    public ResponseEntity<List<AppointmentDTO>> getMyAppointments(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId();
        
        Patient patient = patientService.getPatientByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient.getId());
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentDTO> bookAppointment(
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
        AppointmentDTO appointmentDTO = AppointmentMapper.toDTO(appointment);
        return ResponseEntity.ok(appointmentDTO);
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

    @GetMapping("/dentists")
    public ResponseEntity<List<com.dental.entity.Dentist>> getAvailableDentists() {
        return ResponseEntity.ok(dentistService.getAvailableDentists());
    }
}

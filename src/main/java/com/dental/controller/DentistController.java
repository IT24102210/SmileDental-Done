package com.dental.controller;

import com.dental.entity.Dentist;
import com.dental.entity.Appointment;
import com.dental.entity.Treatment;
import com.dental.entity.Patient;
import com.dental.dto.AppointmentDTO;
import com.dental.dto.MessageResponse;
import com.dental.mapper.AppointmentMapper;
import com.dental.service.DentistService;
import com.dental.service.AppointmentService;
import com.dental.service.TreatmentService;
import com.dental.service.PatientService;
import com.dental.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/dentist")
@PreAuthorize("hasRole('DENTIST')")
public class DentistController {

    @Autowired
    private DentistService dentistService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private TreatmentService treatmentService;

    @Autowired
    private PatientService patientService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            return ResponseEntity.ok(dentist.get());
        } else {
            // Create dentist profile if it doesn't exist
            Dentist newDentist = dentistService.createDentistProfile(userPrincipal.getId());
            return ResponseEntity.ok(newDentist);
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Dentist dentistDetails, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentistOpt = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentistOpt.isPresent()) {
            Dentist updatedDentist = dentistService.updateDentist(dentistOpt.get().getId(), dentistDetails);
            return ResponseEntity.ok(updatedDentist);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/schedule")
    public ResponseEntity<List<AppointmentDTO>> getMySchedule(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            List<Appointment> appointments = appointmentService.getAppointmentsByDentist(dentist.get().getId());
            List<AppointmentDTO> appointmentDTOs = appointments.stream()
                    .map(AppointmentMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(appointmentDTOs);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/schedule/today")
    public ResponseEntity<List<AppointmentDTO>> getTodaysSchedule(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
            List<Appointment> appointments = appointmentService.getAppointmentsByDateRange(
                dentist.get().getId(), startOfDay, endOfDay);
            List<AppointmentDTO> appointmentDTOs = appointments.stream()
                    .map(AppointmentMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(appointmentDTOs);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByDate(
            @RequestParam(required = false) String date,
            Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            List<Appointment> appointments;
            if (date != null && !date.isEmpty()) {
                // Parse the date and get appointments for that specific date
                LocalDate localDate = LocalDate.parse(date);
                LocalDateTime startOfDay = localDate.atStartOfDay();
                LocalDateTime endOfDay = localDate.atTime(23, 59, 59);
                appointments = appointmentService.getAppointmentsByDateRange(
                    dentist.get().getId(), startOfDay, endOfDay);
            } else {
                // Get all appointments for the dentist
                appointments = appointmentService.getAppointmentsByDentist(dentist.get().getId());
            }
            List<AppointmentDTO> appointmentDTOs = appointments.stream()
                    .map(AppointmentMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(appointmentDTOs);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/patients")
    public ResponseEntity<List<Patient>> getMyPatients(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            List<Appointment> appointments = appointmentService.getAppointmentsByDentist(dentist.get().getId());
            List<Patient> patients = appointments.stream()
                .filter(apt -> apt.getStatus() == Appointment.AppointmentStatus.COMPLETED || 
                             apt.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                .map(Appointment::getPatient)
                .distinct()
                .toList();
            return ResponseEntity.ok(patients);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/patients/{patientId}/history")
    public ResponseEntity<List<Treatment>> getPatientHistory(@PathVariable Long patientId) {
        List<Treatment> treatments = treatmentService.getPatientTreatmentHistory(patientId);
        return ResponseEntity.ok(treatments);
    }

    @GetMapping("/treatments")
    public ResponseEntity<List<Treatment>> getMyTreatments(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            List<Treatment> treatments = treatmentService.getTreatmentsByDentist(dentist.get().getId());
            return ResponseEntity.ok(treatments);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/treatments")
    public ResponseEntity<?> recordTreatment(
            @RequestParam Long patientId,
            @RequestParam String treatmentName,
            @RequestParam String description,
            Authentication authentication) {
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            Treatment treatment = treatmentService.createTreatment(
                patientId, dentist.get().getId(), treatmentName, description);
            return ResponseEntity.ok(treatment);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/treatments/{treatmentId}")
    public ResponseEntity<?> updateTreatment(
            @PathVariable Long treatmentId,
            @RequestBody Treatment treatmentDetails,
            Authentication authentication) {
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            Optional<Treatment> treatment = treatmentService.getTreatmentById(treatmentId);
            if (treatment.isPresent() && treatment.get().getDentist().getId().equals(dentist.get().getId())) {
                Treatment updatedTreatment = treatmentService.updateTreatment(treatmentId, treatmentDetails);
                return ResponseEntity.ok(updatedTreatment);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/availability")
    public ResponseEntity<?> setAvailability(
            @RequestParam boolean isAvailable,
            Authentication authentication) {
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
        
        if (dentist.isPresent()) {
            dentistService.setDentistAvailability(dentist.get().getId(), isAvailable);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/appointments/{appointmentId}/status")
    public ResponseEntity<?> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @RequestParam String status,
            Authentication authentication) {
        
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            Optional<Dentist> dentist = dentistService.getDentistByUserId(userPrincipal.getId());
            
            if (dentist.isPresent()) {
                Optional<Appointment> appointment = appointmentService.getAppointmentById(appointmentId);
                if (appointment.isPresent() && appointment.get().getDentist().getId().equals(dentist.get().getId())) {
                    try {
                        Appointment.AppointmentStatus appointmentStatus = Appointment.AppointmentStatus.valueOf(status.toUpperCase());
                        appointmentService.updateAppointmentStatus(appointmentId, appointmentStatus);
                        return ResponseEntity.ok(new com.dental.dto.MessageResponse("Appointment status updated successfully"));
                    } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest().body(new com.dental.dto.MessageResponse("Invalid status: " + status));
                    }
                }
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new com.dental.dto.MessageResponse("Error updating appointment status: " + e.getMessage()));
        }
    }
}

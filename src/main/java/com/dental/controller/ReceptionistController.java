package com.dental.controller;

import com.dental.entity.Appointment;
import com.dental.entity.Patient;
import com.dental.entity.Dentist;
import com.dental.entity.User;
import com.dental.entity.Appointment.AppointmentStatus;
import com.dental.dto.AppointmentDTO;
import com.dental.dto.MessageResponse;
import com.dental.mapper.AppointmentMapper;
import com.dental.service.ReceptionistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/receptionist")
@PreAuthorize("hasRole('RECEPTIONIST')")
public class ReceptionistController {

    @Autowired
    private ReceptionistService receptionistService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("todaysAppointments", receptionistService.getTodaysAppointmentCount());
        dashboard.put("totalPatients", receptionistService.getPatientCount());
        dashboard.put("totalDentists", receptionistService.getDentistCount());
        dashboard.put("upcomingAppointments", receptionistService.getUpcomingAppointments(2));
        dashboard.put("waitingPatients", receptionistService.getWaitingPatients());
        return ResponseEntity.ok(dashboard);
    }

    // Appointment Management
    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments() {
        List<Appointment> appointments = receptionistService.getAllAppointments();
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @GetMapping("/appointments/today")
    public ResponseEntity<List<AppointmentDTO>> getTodaysAppointments() {
        List<Appointment> appointments = receptionistService.getTodaysAppointments();
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @GetMapping("/appointments/status/{status}")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByStatus(@PathVariable String status) {
        AppointmentStatus appointmentStatus = AppointmentStatus.valueOf(status.toUpperCase());
        List<Appointment> appointments = receptionistService.getAppointmentsByStatus(appointmentStatus);
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @GetMapping("/appointments/range")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        List<Appointment> appointments = receptionistService.getAppointmentsByDateRange(start, end);
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @PostMapping("/appointments")
    public ResponseEntity<?> scheduleAppointment(
            @RequestParam Long patientId,
            @RequestParam Long dentistId,
            @RequestParam String appointmentDate,
            @RequestParam String reason) {
        try {
            LocalDateTime dateTime = LocalDateTime.parse(appointmentDate);
            Appointment appointment = receptionistService.scheduleAppointment(patientId, dentistId, dateTime, reason);
            AppointmentDTO appointmentDTO = AppointmentMapper.toDTO(appointment);
            return ResponseEntity.ok(appointmentDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/appointments/{id}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(@PathVariable Long id, @RequestParam String newDate) {
        try {
            LocalDateTime dateTime = LocalDateTime.parse(newDate);
            Appointment appointment = receptionistService.rescheduleAppointment(id, dateTime);
            AppointmentDTO appointmentDTO = AppointmentMapper.toDTO(appointment);
            return ResponseEntity.ok(appointmentDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {
        try {
            receptionistService.cancelAppointment(id);
            return ResponseEntity.ok(new MessageResponse("Appointment cancelled successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            AppointmentStatus appointmentStatus = AppointmentStatus.valueOf(status.toUpperCase());
            Appointment appointment = receptionistService.updateAppointmentStatus(id, appointmentStatus);
            AppointmentDTO appointmentDTO = AppointmentMapper.toDTO(appointment);
            return ResponseEntity.ok(appointmentDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/appointments/{id}/checkin")
    public ResponseEntity<?> checkInPatient(@PathVariable Long id) {
        try {
            Appointment appointment = receptionistService.checkInPatient(id);
            AppointmentDTO appointmentDTO = AppointmentMapper.toDTO(appointment);
            return ResponseEntity.ok(appointmentDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/appointments/{id}/checkout")
    public ResponseEntity<?> checkOutPatient(@PathVariable Long id) {
        try {
            Appointment appointment = receptionistService.checkOutPatient(id);
            AppointmentDTO appointmentDTO = AppointmentMapper.toDTO(appointment);
            return ResponseEntity.ok(appointmentDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Patient Management
    @GetMapping("/patients")
    public ResponseEntity<List<Patient>> getAllPatients() {
        List<Patient> patients = receptionistService.getAllPatients();
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/patients/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        Optional<Patient> patient = receptionistService.getPatientById(id);
        return patient.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/patients/search")
    public ResponseEntity<List<Patient>> searchPatients(@RequestParam String searchTerm) {
        List<Patient> patients = receptionistService.searchPatients(searchTerm);
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/patients/phone/{phone}")
    public ResponseEntity<Patient> getPatientByPhone(@PathVariable String phone) {
        Optional<Patient> patient = receptionistService.getPatientByPhone(phone);
        return patient.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/patients")
    public ResponseEntity<?> registerNewPatient(@RequestBody User user) {
        try {
            Patient patient = receptionistService.registerNewPatient(user);
            return ResponseEntity.ok(patient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/patients/{id}")
    public ResponseEntity<?> updatePatientInfo(@PathVariable Long id, @RequestBody Patient patientDetails) {
        try {
            Patient updatedPatient = receptionistService.updatePatientInfo(id, patientDetails);
            return ResponseEntity.ok(updatedPatient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/patients/{id}/appointments")
    public ResponseEntity<List<AppointmentDTO>> getPatientAppointments(@PathVariable Long id) {
        List<Appointment> appointments = receptionistService.getAppointmentHistory(id);
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    // Dentist Coordination
    @GetMapping("/dentists")
    public ResponseEntity<List<Dentist>> getAllDentists() {
        List<Dentist> dentists = receptionistService.getAllDentists();
        return ResponseEntity.ok(dentists);
    }

    @GetMapping("/dentists/available")
    public ResponseEntity<List<Dentist>> getAvailableDentists() {
        List<Dentist> dentists = receptionistService.getAvailableDentists();
        return ResponseEntity.ok(dentists);
    }

    @GetMapping("/dentists/{id}/schedule")
    public ResponseEntity<List<Appointment>> getDentistSchedule(
            @PathVariable Long id,
            @RequestParam String date) {
        LocalDateTime dateTime = LocalDateTime.parse(date);
        List<Appointment> schedule = receptionistService.getDentistSchedule(id, dateTime);
        return ResponseEntity.ok(schedule);
    }

    @GetMapping("/dentists/{id}/availability")
    public ResponseEntity<Boolean> checkDentistAvailability(
            @PathVariable Long id,
            @RequestParam String appointmentDate) {
        LocalDateTime dateTime = LocalDateTime.parse(appointmentDate);
        boolean isAvailable = receptionistService.isDentistAvailable(id, dateTime);
        return ResponseEntity.ok(isAvailable);
    }

    // Waiting List
    @GetMapping("/waiting-list")
    public ResponseEntity<List<Patient>> getWaitingPatients() {
        List<Patient> waitingPatients = receptionistService.getWaitingPatients();
        return ResponseEntity.ok(waitingPatients);
    }

    @GetMapping("/appointments/upcoming")
    public ResponseEntity<List<AppointmentDTO>> getUpcomingAppointments(
            @RequestParam(defaultValue = "2") int hours) {
        List<Appointment> appointments = receptionistService.getUpcomingAppointments(hours);
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }
}

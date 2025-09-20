package com.dental.controller;

import com.dental.entity.User;
import com.dental.entity.Role;
import com.dental.entity.Appointment;
import com.dental.entity.Dentist;
import com.dental.service.AdminService;
import com.dental.service.DentistService;
import com.dental.service.AppointmentService;
import com.dental.repository.AppointmentRepository;
import com.dental.dto.MessageResponse;
import com.dental.dto.AppointmentDTO;
import com.dental.mapper.AppointmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private DentistService dentistService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private AppointmentRepository appointmentRepository;

    // Dashboard Statistics
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPatients", adminService.getTotalPatients());
        stats.put("totalDentists", adminService.getTotalDentists());
        stats.put("totalUsers", adminService.getTotalUsers());
        stats.put("todaysAppointments", adminService.getTotalAppointmentsToday());
        stats.put("recentUsers", adminService.getRecentlyCreatedUsers(7));
        stats.put("recentAppointments", adminService.getRecentAppointments(7));
        return ResponseEntity.ok(stats);
    }

    // User Management
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/active")
    public ResponseEntity<List<User>> getActiveUsers() {
        List<User> users = adminService.getActiveUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = adminService.getUserById(id);
        return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/users/role/{roleName}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getUsersByRole("ROLE_" + roleName.toUpperCase());
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            User newUser = adminService.createUser(user);
            return ResponseEntity.ok(newUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            User updatedUser = adminService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{id}/deactivate")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        try {
            adminService.deactivateUser(id);
            return ResponseEntity.ok(new MessageResponse("User deactivated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{id}/activate")
    public ResponseEntity<?> activateUser(@PathVariable Long id) {
        try {
            adminService.activateUser(id);
            return ResponseEntity.ok(new MessageResponse("User activated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            adminService.deleteUser(id);
            return ResponseEntity.ok(new MessageResponse("User deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{id}/reset-password")
    public ResponseEntity<?> resetUserPassword(@PathVariable Long id, @RequestParam String newPassword) {
        try {
            adminService.resetUserPassword(id, newPassword);
            return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Role Management
    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = adminService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    // System Monitoring
    @GetMapping("/appointments/today")
    public ResponseEntity<List<Appointment>> getTodaysAppointments() {
        List<Appointment> appointments = adminService.getTodaysAppointments();
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/activity/recent-users")
    public ResponseEntity<List<User>> getRecentUsers(@RequestParam(defaultValue = "7") int days) {
        List<User> users = adminService.getRecentlyCreatedUsers(days);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/activity/recent-appointments")
    public ResponseEntity<List<Appointment>> getRecentAppointments(@RequestParam(defaultValue = "7") int days) {
        List<Appointment> appointments = adminService.getRecentAppointments(days);
        return ResponseEntity.ok(appointments);
    }

    @PostMapping("/send-reminder")
    public ResponseEntity<?> sendReminder(@RequestBody Map<String, Object> reminderData) {
        try {
            Long appointmentId = Long.valueOf(reminderData.get("appointmentId").toString());
            String message = (String) reminderData.get("message");
            String method = (String) reminderData.get("method");
            
            adminService.sendAppointmentReminder(appointmentId, message, method);
            return ResponseEntity.ok(new MessageResponse("Reminder sent successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to send reminder: " + e.getMessage()));
        }
    }

    // Get available dentists for patient booking
    @GetMapping("/dentists/available")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PATIENT') or hasRole('RECEPTIONIST')")
    public ResponseEntity<List<Dentist>> getAvailableDentists() {
        List<Dentist> dentists = dentistService.getAllDentists();
        return ResponseEntity.ok(dentists);
    }

    // Appointment Management
    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date) {
        List<Appointment> appointments;
        
        if (status != null && !status.isEmpty()) {
            // Filter by status - use repository directly since service doesn't have this method
            try {
                appointments = appointmentRepository.findByStatus(com.dental.entity.Appointment.AppointmentStatus.valueOf(status.toUpperCase()));
            } catch (IllegalArgumentException e) {
                appointments = appointmentService.getAllAppointments();
            }
        } else if (date != null && !date.isEmpty()) {
            // Filter by date - get all appointments and filter in memory since service method requires dentistId
            try {
                java.time.LocalDate localDate = java.time.LocalDate.parse(date);
                java.time.LocalDateTime startOfDay = localDate.atStartOfDay();
                java.time.LocalDateTime endOfDay = localDate.atTime(23, 59, 59);
                appointments = appointmentService.getAllAppointments().stream()
                    .filter(apt -> apt.getAppointmentDate().isAfter(startOfDay) && apt.getAppointmentDate().isBefore(endOfDay))
                    .collect(java.util.stream.Collectors.toList());
            } catch (Exception e) {
                appointments = appointmentService.getAllAppointments();
            }
        } else {
            // Get all appointments
            appointments = appointmentService.getAllAppointments();
        }
        
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentMapper::toDTO)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            com.dental.entity.Appointment.AppointmentStatus appointmentStatus = com.dental.entity.Appointment.AppointmentStatus.valueOf(status.toUpperCase());
            
            appointmentService.updateAppointmentStatus(id, appointmentStatus);
            return ResponseEntity.ok(new MessageResponse("Appointment status updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to update appointment status: " + e.getMessage()));
        }
    }
}

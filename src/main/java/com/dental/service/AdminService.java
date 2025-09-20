package com.dental.service;

import com.dental.entity.User;
import com.dental.entity.Role;
import com.dental.entity.Patient;
import com.dental.entity.Dentist;
import com.dental.entity.Appointment;
import com.dental.repository.UserRepository;
import com.dental.repository.RoleRepository;
import com.dental.repository.PatientRepository;
import com.dental.repository.DentistRepository;
import com.dental.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DentistRepository dentistRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // User Management
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getActiveUsers() {
        return userRepository.findByIsActiveTrue();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setIsActive(true);
        
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            Set<Role> managedRoles = new HashSet<>();
            for (Role role : user.getRoles()) {
                Role.RoleName roleName = role.getName();
                Optional<Role> existingRole = roleRepository.findByName(roleName);
                if (existingRole.isPresent()) {
                    managedRoles.add(existingRole.get());
                } else {
                    Role newRole = new Role(roleName);
                    roleRepository.save(newRole);
                    managedRoles.add(newRole);
                }
            }
            user.setRoles(managedRoles);
        } else {
            Optional<Role> defaultRole = roleRepository.findByName(Role.RoleName.ROLE_PATIENT);
            if (defaultRole.isPresent()) {
                user.setRoles(Collections.singleton(defaultRole.get()));
            } else {
                Role newRole = new Role(Role.RoleName.ROLE_PATIENT);
                roleRepository.save(newRole);
                user.setRoles(Collections.singleton(newRole));
            }
        }
        
        return userRepository.save(user);
    }

    public User createUser(User user, Set<Role> roles) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(roles);
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setFirstName(userDetails.getFirstName());
            user.setLastName(userDetails.getLastName());
            user.setEmail(userDetails.getEmail());
            user.setPhone(userDetails.getPhone());
            user.setAddress(userDetails.getAddress());
            user.setIsActive(userDetails.getIsActive());
            
            // Handle roles properly
            if (userDetails.getRoles() != null && !userDetails.getRoles().isEmpty()) {
                Set<Role> managedRoles = new HashSet<>();
                for (Role role : userDetails.getRoles()) {
                    Role.RoleName roleName = role.getName();
                    Optional<Role> existingRole = roleRepository.findByName(roleName);
                    if (existingRole.isPresent()) {
                        managedRoles.add(existingRole.get());
                    } else {
                        // Create new role if it doesn't exist
                        Role newRole = new Role(roleName);
                        roleRepository.save(newRole);
                        managedRoles.add(newRole);
                    }
                }
                user.setRoles(managedRoles);
            }
            
            return userRepository.save(user);
        }
        throw new RuntimeException("User not found with id: " + id);
    }

    public void deactivateUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setIsActive(false);
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found with id: " + id);
        }
    }

    public void activateUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setIsActive(true);
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found with id: " + id);
        }
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public List<User> getUsersByRole(String roleName) {
        return userRepository.findByRoleName(roleName);
    }

    // System Statistics
    public long getTotalPatients() {
        return patientRepository.count();
    }

    public long getTotalDentists() {
        return dentistRepository.count();
    }

    public long getTotalUsers() {
        return userRepository.count();
    }

    public long getTotalAppointmentsToday() {
        return appointmentRepository.findTodaysAppointments().size();
    }

    public List<Appointment> getTodaysAppointments() {
        return appointmentRepository.findTodaysAppointments();
    }

    // Role Management
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Optional<Role> getRoleByName(Role.RoleName roleName) {
        return roleRepository.findByName(roleName);
    }

    // System Activity Monitoring
    public List<User> getRecentlyCreatedUsers(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return userRepository.findAll().stream()
                .filter(user -> user.getCreatedAt().isAfter(since))
                .toList();
    }

    public List<Appointment> getRecentAppointments(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return appointmentRepository.findAll().stream()
                .filter(appointment -> appointment.getCreatedAt().isAfter(since))
                .toList();
    }

    // Password Reset
    public void resetUserPassword(Long userId, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found with id: " + userId);
        }
    }

    // Appointment Reminder
    public void sendAppointmentReminder(Long appointmentId, String message, String method) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            User patientUser = appointment.getPatient().getUser();
            
            // In a real implementation, this would send actual emails/SMS
            // For now, we'll just log the reminder
            System.out.println("Sending " + method + " reminder for appointment " + appointmentId + ": " + message);
            System.out.println("Patient: " + patientUser.getFirstName() + " " + patientUser.getLastName());
            System.out.println("Email: " + patientUser.getEmail());
            System.out.println("Phone: " + patientUser.getPhone());
            
            // TODO: Implement actual email/SMS sending logic
            // This could integrate with services like SendGrid, Twilio, etc.
        } else {
            throw new RuntimeException("Appointment not found with id: " + appointmentId);
        }
    }
}

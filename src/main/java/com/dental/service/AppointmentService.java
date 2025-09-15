package com.dental.service;

import com.dental.entity.Appointment;
import com.dental.entity.Patient;
import com.dental.entity.Dentist;
import com.dental.entity.Appointment.AppointmentStatus;
import com.dental.repository.AppointmentRepository;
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
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DentistRepository dentistRepository;

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getAppointmentsByDentist(Long dentistId) {
        return appointmentRepository.findByDentistId(dentistId);
    }

    public List<Appointment> getTodaysAppointments() {
        return appointmentRepository.findTodaysAppointments();
    }

    public Appointment createAppointment(Long patientId, Long dentistId, LocalDateTime appointmentDate, String reason) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        Optional<Dentist> dentist = dentistRepository.findById(dentistId);

        if (patient.isPresent() && dentist.isPresent()) {
            // Check for conflicts
            if (hasConflict(dentistId, appointmentDate)) {
                throw new RuntimeException("Dentist is not available at the requested time");
            }

            Appointment appointment = new Appointment(patient.get(), dentist.get(), appointmentDate, reason);
            return appointmentRepository.save(appointment);
        }
        throw new RuntimeException("Patient or Dentist not found");
    }

    public Appointment updateAppointment(Long id, Appointment appointmentDetails) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setAppointmentDate(appointmentDetails.getAppointmentDate());
            appointment.setReason(appointmentDetails.getReason());
            appointment.setNotes(appointmentDetails.getNotes());
            appointment.setStatus(appointmentDetails.getStatus());
            appointment.setDurationMinutes(appointmentDetails.getDurationMinutes());
            return appointmentRepository.save(appointment);
        }
        throw new RuntimeException("Appointment not found with id: " + id);
    }

    public Appointment updateAppointmentStatus(Long id, AppointmentStatus status) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setStatus(status);
            return appointmentRepository.save(appointment);
        }
        throw new RuntimeException("Appointment not found with id: " + id);
    }

    public void cancelAppointment(Long id) {
        updateAppointmentStatus(id, AppointmentStatus.CANCELLED);
    }

    public void deleteAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }

    public List<Appointment> getAppointmentsByDateRange(Long dentistId, LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findByDentistAndDateRange(dentistId, startDate, endDate);
    }

    public List<Appointment> getPatientAppointmentsByDateRange(Long patientId, LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findByPatientAndDateRange(patientId, startDate, endDate);
    }

    public List<Appointment> getUpcomingAppointmentsForReminder() {
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime dayAfterTomorrow = LocalDateTime.now().plusDays(2);
        return appointmentRepository.findUpcomingAppointmentsForReminder(tomorrow, dayAfterTomorrow);
    }

    public void markReminderSent(Long appointmentId) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setReminderSent(true);
            appointmentRepository.save(appointment);
        }
    }

    private boolean hasConflict(Long dentistId, LocalDateTime appointmentDate) {
        LocalDateTime startTime = appointmentDate.minusMinutes(30);
        LocalDateTime endTime = appointmentDate.plusMinutes(90);
        
        List<Appointment> conflictingAppointments = appointmentRepository
                .findByDentistAndDateRange(dentistId, startTime, endTime);
        
        return !conflictingAppointments.isEmpty();
    }

    public List<LocalDateTime> getAvailableSlots(Long dentistId, LocalDateTime date) {
        // This would implement logic to get available time slots for a dentist on a given date
        // For simplicity, returning empty list - would need to implement based on dentist availability
        return List.of();
    }
}

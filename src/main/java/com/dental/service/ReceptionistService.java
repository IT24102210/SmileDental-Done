package com.dental.service;

import com.dental.entity.Appointment;
import com.dental.entity.Patient;
import com.dental.entity.Dentist;
import com.dental.entity.User;
import com.dental.entity.Appointment.AppointmentStatus;
import com.dental.repository.AppointmentRepository;
import com.dental.repository.PatientRepository;
import com.dental.repository.DentistRepository;
import com.dental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReceptionistService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DentistRepository dentistRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DentistService dentistService;

    // Appointment Management
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> getTodaysAppointments() {
        return appointmentRepository.findTodaysAppointments();
    }

    public List<Appointment> getAppointmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findAll().stream()
                .filter(appointment -> 
                    appointment.getAppointmentDate().isAfter(startDate) && 
                    appointment.getAppointmentDate().isBefore(endDate))
                .toList();
    }

    public Appointment scheduleAppointment(Long patientId, Long dentistId, LocalDateTime appointmentDate, String reason) {
        return appointmentService.createAppointment(patientId, dentistId, appointmentDate, reason);
    }

    public Appointment rescheduleAppointment(Long appointmentId, LocalDateTime newDate) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setAppointmentDate(newDate);
            return appointmentRepository.save(appointment);
        }
        throw new RuntimeException("Appointment not found with id: " + appointmentId);
    }

    public void cancelAppointment(Long appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
    }

    public Appointment updateAppointmentStatus(Long appointmentId, AppointmentStatus status) {
        return appointmentService.updateAppointmentStatus(appointmentId, status);
    }

    // Patient Management
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public List<Patient> searchPatients(String searchTerm) {
        return patientRepository.findByNameContaining(searchTerm);
    }

    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    public Optional<Patient> getPatientByPhone(String phone) {
        return patientRepository.findByPhone(phone);
    }

    public Patient registerNewPatient(User user) {
        User savedUser = userRepository.save(user);
        return patientService.createPatientProfile(savedUser.getId());
    }

    public Patient updatePatientInfo(Long patientId, Patient patientDetails) {
        return patientService.updatePatient(patientId, patientDetails);
    }

    // Dentist Coordination
    public List<Dentist> getAllDentists() {
        return dentistRepository.findAll();
    }

    public List<Dentist> getAvailableDentists() {
        return dentistRepository.findByIsAvailableTrue();
    }

    public List<Appointment> getDentistSchedule(Long dentistId, LocalDateTime date) {
        LocalDateTime startOfDay = date.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = date.withHour(23).withMinute(59).withSecond(59);
        return appointmentRepository.findByDentistAndDateRange(dentistId, startOfDay, endOfDay);
    }

    public boolean isDentistAvailable(Long dentistId, LocalDateTime appointmentDate) {
        LocalDateTime startTime = appointmentDate.minusMinutes(30);
        LocalDateTime endTime = appointmentDate.plusMinutes(90);
        
        List<Appointment> conflictingAppointments = appointmentRepository
                .findByDentistAndDateRange(dentistId, startTime, endTime);
        
        return conflictingAppointments.isEmpty();
    }

    // Daily Operations
    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatus(status);
    }

    public long getTodaysAppointmentCount() {
        return appointmentRepository.findTodaysAppointments().size();
    }

    public List<Appointment> getUpcomingAppointments(int hours) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusHours(hours);
        return appointmentRepository.findAll().stream()
                .filter(appointment -> 
                    appointment.getAppointmentDate().isAfter(now) && 
                    appointment.getAppointmentDate().isBefore(future))
                .toList();
    }

    // Check-in/Check-out
    public Appointment checkInPatient(Long appointmentId) {
        return updateAppointmentStatus(appointmentId, AppointmentStatus.IN_PROGRESS);
    }

    public Appointment checkOutPatient(Long appointmentId) {
        return updateAppointmentStatus(appointmentId, AppointmentStatus.COMPLETED);
    }

    // Waiting List Management
    public List<Patient> getWaitingPatients() {
        return getAppointmentsByStatus(AppointmentStatus.CONFIRMED).stream()
                .filter(appointment -> appointment.getAppointmentDate().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .map(Appointment::getPatient)
                .toList();
    }

    // Reports
    public long getPatientCount() {
        return patientRepository.count();
    }

    public long getDentistCount() {
        return dentistRepository.count();
    }

    public List<Appointment> getAppointmentHistory(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }
}

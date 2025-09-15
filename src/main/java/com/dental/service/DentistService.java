package com.dental.service;

import com.dental.entity.Dentist;
import com.dental.entity.User;
import com.dental.entity.DentistAvailability;
import com.dental.repository.DentistRepository;
import com.dental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DentistService {

    @Autowired
    private DentistRepository dentistRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Dentist> getAllDentists() {
        return dentistRepository.findAll();
    }

    public List<Dentist> getAvailableDentists() {
        return dentistRepository.findByIsAvailableTrue();
    }

    public Optional<Dentist> getDentistById(Long id) {
        return dentistRepository.findById(id);
    }

    public Optional<Dentist> getDentistByUserId(Long userId) {
        return dentistRepository.findByUserId(userId);
    }

    public Dentist saveDentist(Dentist dentist) {
        return dentistRepository.save(dentist);
    }

    public Dentist createDentistProfile(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            Dentist dentist = new Dentist(userOpt.get());
            return dentistRepository.save(dentist);
        }
        throw new RuntimeException("User not found with id: " + userId);
    }

    public Dentist updateDentist(Long id, Dentist dentistDetails) {
        Optional<Dentist> dentistOpt = dentistRepository.findById(id);
        if (dentistOpt.isPresent()) {
            Dentist dentist = dentistOpt.get();
            dentist.setLicenseNumber(dentistDetails.getLicenseNumber());
            dentist.setSpecialization(dentistDetails.getSpecialization());
            dentist.setExperienceYears(dentistDetails.getExperienceYears());
            dentist.setQualification(dentistDetails.getQualification());
            dentist.setConsultationFee(dentistDetails.getConsultationFee());
            dentist.setIsAvailable(dentistDetails.getIsAvailable());
            return dentistRepository.save(dentist);
        }
        throw new RuntimeException("Dentist not found with id: " + id);
    }

    public void deleteDentist(Long id) {
        dentistRepository.deleteById(id);
    }

    public List<Dentist> searchDentists(String name) {
        return dentistRepository.findByNameContaining(name);
    }

    public List<Dentist> getDentistsBySpecialization(String specialization) {
        return dentistRepository.findBySpecializationAndAvailable(specialization);
    }

    public void setDentistAvailability(Long dentistId, boolean isAvailable) {
        Optional<Dentist> dentistOpt = dentistRepository.findById(dentistId);
        if (dentistOpt.isPresent()) {
            Dentist dentist = dentistOpt.get();
            dentist.setIsAvailable(isAvailable);
            dentistRepository.save(dentist);
        } else {
            throw new RuntimeException("Dentist not found with id: " + dentistId);
        }
    }

    public List<DentistAvailability> getDentistAvailability(Long dentistId) {
        Optional<Dentist> dentist = dentistRepository.findById(dentistId);
        return dentist.map(Dentist::getAvailabilities).orElse(List.of());
    }
}

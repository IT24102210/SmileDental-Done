package com.dental.repository;

import com.dental.entity.Dentist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DentistRepository extends JpaRepository<Dentist, Long> {
    Optional<Dentist> findByUserId(Long userId);
    
    List<Dentist> findByIsAvailableTrue();
    
    @Query("SELECT d FROM Dentist d WHERE d.specialization = :specialization AND d.isAvailable = true")
    List<Dentist> findBySpecializationAndAvailable(String specialization);
    
    @Query("SELECT d FROM Dentist d WHERE d.user.firstName LIKE %:name% OR d.user.lastName LIKE %:name%")
    List<Dentist> findByNameContaining(String name);
}

package com.dental.repository;

import com.dental.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserId(Long userId);
    
    @Query("SELECT p FROM Patient p WHERE p.user.firstName LIKE %:name% OR p.user.lastName LIKE %:name%")
    List<Patient> findByNameContaining(String name);
    
    @Query("SELECT p FROM Patient p WHERE p.user.phone = :phone")
    Optional<Patient> findByPhone(String phone);
    
    @Query("SELECT p FROM Patient p WHERE p.user.email = :email")
    Optional<Patient> findByEmail(String email);
}

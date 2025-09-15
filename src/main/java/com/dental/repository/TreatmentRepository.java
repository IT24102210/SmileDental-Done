package com.dental.repository;

import com.dental.entity.Treatment;
import com.dental.entity.Treatment.TreatmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TreatmentRepository extends JpaRepository<Treatment, Long> {
    List<Treatment> findByPatientId(Long patientId);
    List<Treatment> findByDentistId(Long dentistId);
    List<Treatment> findByStatus(TreatmentStatus status);
    
    @Query("SELECT t FROM Treatment t WHERE t.patient.id = :patientId ORDER BY t.treatmentDate DESC")
    List<Treatment> findByPatientIdOrderByDateDesc(Long patientId);
    
    @Query("SELECT t FROM Treatment t WHERE t.followUpRequired = true AND t.followUpDate <= :date")
    List<Treatment> findTreatmentsRequiringFollowUp(LocalDateTime date);
}

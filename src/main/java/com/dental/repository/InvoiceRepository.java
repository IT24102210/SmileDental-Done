package com.dental.repository;

import com.dental.entity.Invoice;
import com.dental.entity.Invoice.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    List<Invoice> findByPatientId(Long patientId);
    List<Invoice> findByStatus(InvoiceStatus status);
    
    @Query("SELECT i FROM Invoice i WHERE i.dueDate < :date AND i.status = 'PENDING'")
    List<Invoice> findOverdueInvoices(LocalDateTime date);
    
    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE DATE(i.invoiceDate) = CURRENT_DATE")
    Double getTodaysEarnings();
    
    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.invoiceDate BETWEEN :startDate AND :endDate")
    Double getEarningsBetweenDates(LocalDateTime startDate, LocalDateTime endDate);
}

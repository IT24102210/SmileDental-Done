package com.dental.service;

import com.dental.entity.Invoice;
import com.dental.entity.Payment;
import com.dental.entity.InvoiceItem;
import com.dental.entity.Patient;
import com.dental.entity.Invoice.InvoiceStatus;
import com.dental.entity.Payment.PaymentMethod;
import com.dental.repository.InvoiceRepository;
import com.dental.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BillingService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PatientRepository patientRepository;

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    public Optional<Invoice> getInvoiceByNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber);
    }

    public List<Invoice> getInvoicesByPatient(Long patientId) {
        return invoiceRepository.findByPatientId(patientId);
    }

    public List<Invoice> getInvoicesByStatus(InvoiceStatus status) {
        return invoiceRepository.findByStatus(status);
    }

    public List<Invoice> getOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices(LocalDateTime.now());
    }

    public Invoice createInvoice(Long patientId, String invoiceNumber) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        if (patient.isPresent()) {
            Invoice invoice = new Invoice(patient.get(), invoiceNumber);
            return invoiceRepository.save(invoice);
        }
        throw new RuntimeException("Patient not found with id: " + patientId);
    }

    public Invoice updateInvoice(Long id, Invoice invoiceDetails) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(id);
        if (invoiceOpt.isPresent()) {
            Invoice invoice = invoiceOpt.get();
            invoice.setDueDate(invoiceDetails.getDueDate());
            invoice.setSubtotal(invoiceDetails.getSubtotal());
            invoice.setTaxAmount(invoiceDetails.getTaxAmount());
            invoice.setDiscountAmount(invoiceDetails.getDiscountAmount());
            invoice.setTotalAmount(invoiceDetails.getTotalAmount());
            invoice.setNotes(invoiceDetails.getNotes());
            return invoiceRepository.save(invoice);
        }
        throw new RuntimeException("Invoice not found with id: " + id);
    }

    public Invoice updateInvoiceStatus(Long id, InvoiceStatus status) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(id);
        if (invoiceOpt.isPresent()) {
            Invoice invoice = invoiceOpt.get();
            invoice.setStatus(status);
            return invoiceRepository.save(invoice);
        }
        throw new RuntimeException("Invoice not found with id: " + id);
    }

    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }

    public Payment processPayment(Long invoiceId, Double amount, PaymentMethod paymentMethod, String referenceNumber) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isPresent()) {
            Invoice invoice = invoiceOpt.get();
            Payment payment = new Payment(invoice, amount, paymentMethod);
            payment.setReferenceNumber(referenceNumber);
            
            // Update invoice paid amount
            invoice.setPaidAmount(invoice.getPaidAmount() + amount);
            
            // Update invoice status based on payment
            if (invoice.getPaidAmount() >= invoice.getTotalAmount()) {
                invoice.setStatus(InvoiceStatus.PAID);
            }
            
            invoiceRepository.save(invoice);
            return payment;
        }
        throw new RuntimeException("Invoice not found with id: " + invoiceId);
    }

    public Double getTodaysEarnings() {
        Double earnings = invoiceRepository.getTodaysEarnings();
        return earnings != null ? earnings : 0.0;
    }

    public Double getEarningsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        Double earnings = invoiceRepository.getEarningsBetweenDates(startDate, endDate);
        return earnings != null ? earnings : 0.0;
    }

    public String generateInvoiceNumber() {
        String prefix = "INV";
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 8);
    }

    public Invoice addInvoiceItem(Long invoiceId, String description, Integer quantity, Double unitPrice) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isPresent()) {
            Invoice invoice = invoiceOpt.get();
            InvoiceItem item = new InvoiceItem(invoice, description, quantity, unitPrice);
            invoice.getInvoiceItems().add(item);
            
            // Recalculate totals
            Double subtotal = invoice.getInvoiceItems().stream()
                    .mapToDouble(InvoiceItem::getTotalPrice)
                    .sum();
            invoice.setSubtotal(subtotal);
            invoice.setTotalAmount(subtotal + invoice.getTaxAmount() - invoice.getDiscountAmount());
            
            return invoiceRepository.save(invoice);
        }
        throw new RuntimeException("Invoice not found with id: " + invoiceId);
    }
}

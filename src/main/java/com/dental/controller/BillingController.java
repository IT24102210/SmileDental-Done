package com.dental.controller;

import com.dental.entity.Invoice;
import com.dental.entity.Payment;
import com.dental.entity.Invoice.InvoiceStatus;
import com.dental.entity.Payment.PaymentMethod;
import com.dental.service.BillingService;
import com.dental.dto.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/billing")
@PreAuthorize("hasRole('BILLING_ASSISTANT')")
public class BillingController {

    @Autowired
    private BillingService billingService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getBillingDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("todaysEarnings", billingService.getTodaysEarnings());
        dashboard.put("pendingInvoices", billingService.getInvoicesByStatus(InvoiceStatus.PENDING).size());
        dashboard.put("overdueInvoices", billingService.getOverdueInvoices().size());
        dashboard.put("paidInvoices", billingService.getInvoicesByStatus(InvoiceStatus.PAID).size());
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/invoices")
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        List<Invoice> invoices = billingService.getAllInvoices();
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable Long id) {
        Optional<Invoice> invoice = billingService.getInvoiceById(id);
        return invoice.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/invoices/number/{invoiceNumber}")
    public ResponseEntity<Invoice> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        Optional<Invoice> invoice = billingService.getInvoiceByNumber(invoiceNumber);
        return invoice.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/invoices/patient/{patientId}")
    public ResponseEntity<List<Invoice>> getInvoicesByPatient(@PathVariable Long patientId) {
        List<Invoice> invoices = billingService.getInvoicesByPatient(patientId);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/invoices/status/{status}")
    public ResponseEntity<List<Invoice>> getInvoicesByStatus(@PathVariable String status) {
        InvoiceStatus invoiceStatus = InvoiceStatus.valueOf(status.toUpperCase());
        List<Invoice> invoices = billingService.getInvoicesByStatus(invoiceStatus);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/invoices/overdue")
    public ResponseEntity<List<Invoice>> getOverdueInvoices() {
        List<Invoice> invoices = billingService.getOverdueInvoices();
        return ResponseEntity.ok(invoices);
    }

    @PostMapping("/invoices")
    public ResponseEntity<?> createInvoice(@RequestParam Long patientId) {
        try {
            String invoiceNumber = billingService.generateInvoiceNumber();
            Invoice invoice = billingService.createInvoice(patientId, invoiceNumber);
            return ResponseEntity.ok(invoice);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/invoices/{id}")
    public ResponseEntity<?> updateInvoice(@PathVariable Long id, @RequestBody Invoice invoiceDetails) {
        try {
            Invoice updatedInvoice = billingService.updateInvoice(id, invoiceDetails);
            return ResponseEntity.ok(updatedInvoice);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/invoices/{id}/status")
    public ResponseEntity<?> updateInvoiceStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            InvoiceStatus invoiceStatus = InvoiceStatus.valueOf(status.toUpperCase());
            Invoice updatedInvoice = billingService.updateInvoiceStatus(id, invoiceStatus);
            return ResponseEntity.ok(updatedInvoice);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/invoices/{id}/items")
    public ResponseEntity<?> addInvoiceItem(
            @PathVariable Long id,
            @RequestParam String description,
            @RequestParam Integer quantity,
            @RequestParam Double unitPrice) {
        try {
            Invoice updatedInvoice = billingService.addInvoiceItem(id, description, quantity, unitPrice);
            return ResponseEntity.ok(updatedInvoice);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/payments")
    public ResponseEntity<?> processPayment(
            @RequestParam Long invoiceId,
            @RequestParam Double amount,
            @RequestParam String paymentMethod,
            @RequestParam(required = false) String referenceNumber) {
        try {
            PaymentMethod method = PaymentMethod.valueOf(paymentMethod.toUpperCase());
            Payment payment = billingService.processPayment(invoiceId, amount, method, referenceNumber);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/earnings/today")
    public ResponseEntity<Double> getTodaysEarnings() {
        Double earnings = billingService.getTodaysEarnings();
        return ResponseEntity.ok(earnings);
    }

    @GetMapping("/earnings/range")
    public ResponseEntity<Double> getEarningsInRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        Double earnings = billingService.getEarningsBetweenDates(start, end);
        return ResponseEntity.ok(earnings);
    }

    @DeleteMapping("/invoices/{id}")
    public ResponseEntity<?> deleteInvoice(@PathVariable Long id) {
        try {
            billingService.deleteInvoice(id);
            return ResponseEntity.ok(new MessageResponse("Invoice deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}

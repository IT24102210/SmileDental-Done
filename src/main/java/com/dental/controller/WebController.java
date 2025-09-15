package com.dental.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class WebController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/patient")
    public String patientDashboard() {
        return "patient/dashboard";
    }

    @GetMapping("/dentist")
    public String dentistDashboard() {
        return "dentist/dashboard";
    }

    @GetMapping("/admin")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/receptionist")
    public String receptionistDashboard() {
        return "receptionist/dashboard";
    }

    @GetMapping("/billing")
    public String billingDashboard() {
        return "billing/dashboard";
    }

    @GetMapping("/inventory")
    public String inventoryDashboard() {
        return "inventory/dashboard";
    }
}

package com.dental.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        for (GrantedAuthority auth : authentication.getAuthorities()) {
            String authority = auth.getAuthority();
            switch (authority) {
                case "ROLE_ADMIN":
                    response.sendRedirect("/admin/dashboard");
                    return;
                case "ROLE_RECEPTIONIST":
                    response.sendRedirect("/receptionist/dashboard");
                    return;
                case "ROLE_PATIENT":
                    response.sendRedirect("/patient/dashboard");
                    return;
                case "ROLE_INVENTORY_MANAGER":
                    response.sendRedirect("/inventory/dashboard");
                    return;
                case "ROLE_DENTIST":
                    response.sendRedirect("/dentist/dashboard");
                    return;
                case "ROLE_BILLING_ASSISTANT":
                    response.sendRedirect("/billing/dashboard");
                    return;
            }
        }
        // Default redirect if no specific role matches
        response.sendRedirect("/dashboard");
    }
}

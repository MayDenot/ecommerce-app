package com.example.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DemoAdminAccount {
    private final String email;

    public DemoAdminAccount(@Value("${demo.admin-email}") String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("DEMO_ADMIN_EMAIL debe contener el correo de la cuenta demo.");
        }
        this.email = email.trim();
    }

    public boolean matches(String candidateEmail) {
        return candidateEmail != null
                && email.equalsIgnoreCase(candidateEmail.trim());
    }
}

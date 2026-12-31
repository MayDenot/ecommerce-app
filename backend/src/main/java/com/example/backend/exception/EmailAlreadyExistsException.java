package com.example.backend.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String ignoredEmail) {
        super("Este correo electrónico ya está registrado.");
    }
}

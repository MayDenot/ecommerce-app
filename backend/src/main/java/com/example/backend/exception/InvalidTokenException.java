package com.example.backend.exception;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException() {
        super("La sesión venció. Iniciá sesión nuevamente.");
    }
}

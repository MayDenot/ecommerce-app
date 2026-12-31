package com.example.backend.exception;

public class DemoAccountReadOnlyException extends RuntimeException {
    public DemoAccountReadOnlyException() {
        super("La cuenta de demostración es de solo lectura y no permite modificar sus datos.");
    }
}

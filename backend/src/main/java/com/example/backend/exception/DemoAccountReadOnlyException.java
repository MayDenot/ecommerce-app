package com.example.backend.exception;

public class DemoAccountReadOnlyException extends RuntimeException {
    public DemoAccountReadOnlyException() {
        this("Por seguridad, la cuenta de demostración no se puede eliminar ni modificar.");
    }

    public DemoAccountReadOnlyException(String message) {
        super(message);
    }
}

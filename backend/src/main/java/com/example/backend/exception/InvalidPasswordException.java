package com.example.backend.exception;

public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException() {
        super("El correo electrónico o la contraseña son incorrectos.");
    }
}

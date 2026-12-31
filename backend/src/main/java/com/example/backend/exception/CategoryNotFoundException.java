package com.example.backend.exception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(Long id) {
        super("No se encontró la categoría solicitada.");
    }

    public CategoryNotFoundException(String name) {
        super("No se encontró la categoría solicitada.");
    }
}

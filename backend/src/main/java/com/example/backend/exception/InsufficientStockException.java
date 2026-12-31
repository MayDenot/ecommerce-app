package com.example.backend.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Integer stock) {
        super(stock == 0
                ? "Este producto no tiene stock disponible."
                : "No hay stock suficiente. Quedan " + stock + " unidades disponibles.");
    }
}

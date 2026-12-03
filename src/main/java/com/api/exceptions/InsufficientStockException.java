package com.api.exceptions;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String nombreProducto, int stockDisponible, int cantidadSolicitada) {
        super("Stock insuficiente para el producto '" + nombreProducto
                + "'. Disponible: " + stockDisponible + ", solicitado: " + cantidadSolicitada);
    }

    public InsufficientStockException(String message) {
        super(message);
    }
}

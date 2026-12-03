package com.api.exceptions;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException(Long productoId) {
        super("El producto con id " + productoId + " no se encuentra en el carrito del usuario");
    }

    public CartItemNotFoundException(String message) {
        super(message);
    }
}

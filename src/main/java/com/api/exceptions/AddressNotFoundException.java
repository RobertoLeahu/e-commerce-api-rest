package com.api.exceptions;

public class AddressNotFoundException extends RuntimeException {
    public AddressNotFoundException(Long id) {
        super("Dirección con id " + id + " no encontrada");
    }
}

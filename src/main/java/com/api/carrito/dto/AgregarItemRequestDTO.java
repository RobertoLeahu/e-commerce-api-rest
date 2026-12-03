package com.api.carrito.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AgregarItemRequestDTO(
        @NotNull
        Long productoId,
        @NotNull
        @Min(value = 1, message = "La cantidad minima es 1.")
        Integer cantidad
) {}

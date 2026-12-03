package com.api.carrito.dto;

import java.math.BigDecimal;

public record ItemCarritoResponseDTO(
    Long productoId,
    String nombreProducto,
    String imagenUrl,
    BigDecimal precioUnitario,
    Integer cantidad,
    Integer stockDisponible,
    BigDecimal subtotal
) {}

package com.api.carrito.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponseDTO(
        Long id,
        Long usuarioId,
        List<ItemCarritoResponseDTO> items,
        Integer totalProductos,
        BigDecimal totalPrecio
) {}

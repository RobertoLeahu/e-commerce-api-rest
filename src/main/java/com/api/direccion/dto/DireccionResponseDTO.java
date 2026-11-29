package com.api.direccion.dto;

public record DireccionResponseDTO(
        Long id,
        String titulo,
        String calle,
        String ciudad,
        String provincia,
        String codigoPostal,
        String pais,
        Long idUsuario
) {}

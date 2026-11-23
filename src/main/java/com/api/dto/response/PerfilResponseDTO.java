package com.api.dto.response;

public record PerfilResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String telefono,
        Long idUsuario
) {}

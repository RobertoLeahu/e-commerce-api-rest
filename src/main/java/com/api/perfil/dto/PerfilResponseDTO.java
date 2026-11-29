package com.api.perfil.dto;

public record PerfilResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String telefono,
        Long idUsuario
) {}

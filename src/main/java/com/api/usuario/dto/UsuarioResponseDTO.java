package com.api.usuario.dto;

import com.api.usuario.model.Rol;

public record UsuarioResponseDTO(
        Long id,
        String email,
        Rol rol
) {}

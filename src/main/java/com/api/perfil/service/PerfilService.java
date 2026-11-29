package com.api.perfil.service;

import com.api.perfil.dto.PerfilRequestDTO;
import com.api.perfil.dto.PerfilResponseDTO;

import java.util.List;

public interface PerfilService {
    PerfilResponseDTO crearPerfil(PerfilRequestDTO perfilRequestDTO);
    List<PerfilResponseDTO> obtenerPerfiles();
    PerfilResponseDTO obtenerPerfilPorIdDeUsuario(Long idUsuario);
    PerfilResponseDTO actualizarPerfil(Long idUsuario, PerfilRequestDTO perfilRequestDTO);
}

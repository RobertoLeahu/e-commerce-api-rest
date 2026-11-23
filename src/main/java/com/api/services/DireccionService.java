package com.api.services;

import com.api.dto.request.DireccionRequestDTO;
import com.api.dto.response.DireccionResponseDTO;

import java.util.List;

public interface DireccionService {
    DireccionResponseDTO crearDireccion(Long idUsuario, DireccionRequestDTO direccionRequestDTO);
    List<DireccionResponseDTO> obtenerDireccionesPorUsuario(Long idUsuario);
    DireccionResponseDTO obtenerDireccionPorId(Long id);
    DireccionResponseDTO actualizarDireccion(Long id, DireccionRequestDTO direccionRequestDTO);
    String borrarDireccion(Long id);
}

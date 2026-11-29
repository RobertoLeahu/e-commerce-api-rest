package com.api.direccion.service;

import com.api.direccion.dto.DireccionRequestDTO;
import com.api.direccion.dto.DireccionResponseDTO;

import java.util.List;

public interface DireccionService {
    DireccionResponseDTO crearDireccion(Long idUsuario, DireccionRequestDTO direccionRequestDTO);
    List<DireccionResponseDTO> obtenerDireccionesPorUsuario(Long idUsuario);
    DireccionResponseDTO obtenerDireccionPorId(Long id);
    DireccionResponseDTO actualizarDireccion(Long id, DireccionRequestDTO direccionRequestDTO);
    String borrarDireccion(Long id);
}

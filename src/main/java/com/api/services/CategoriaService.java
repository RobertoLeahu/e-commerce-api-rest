package com.api.services;

import com.api.dto.request.CategoriaRequestDTO;
import com.api.dto.response.CategoriaResponseDTO;

import java.util.List;

public interface CategoriaService {
    List<CategoriaResponseDTO> obtenerCategorias();
    CategoriaResponseDTO obtenerCategoriaPorId(Long id);
    CategoriaResponseDTO crearCategoria(CategoriaRequestDTO categoriaRequestDTO);
    CategoriaResponseDTO actualizarCategoria(Long id, CategoriaRequestDTO categoriaRequestDTO);
    String borrarCategoria(Long id);
}

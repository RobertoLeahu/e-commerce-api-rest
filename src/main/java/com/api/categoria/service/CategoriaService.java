package com.api.categoria.service;

import com.api.categoria.dto.CategoriaRequestDTO;
import com.api.categoria.dto.CategoriaResponseDTO;

import java.util.List;

public interface CategoriaService {
    List<CategoriaResponseDTO> obtenerCategorias();
    CategoriaResponseDTO obtenerCategoriaPorId(Long id);
    CategoriaResponseDTO crearCategoria(CategoriaRequestDTO categoriaRequestDTO);
    CategoriaResponseDTO actualizarCategoria(Long id, CategoriaRequestDTO categoriaRequestDTO);
    String borrarCategoria(Long id);
}

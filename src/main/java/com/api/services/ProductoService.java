package com.api.services;

import com.api.dto.request.ProductoRequestDTO;
import com.api.dto.response.ProductoResponseDTO;

import java.util.List;

public interface ProductoService {
    ProductoResponseDTO guardarProducto(ProductoRequestDTO productoRequestDTO);
    List<ProductoResponseDTO> obtenerProductos();
    ProductoResponseDTO obtenerProductoPorId(Long id);
    ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO productoRequestDTO);
    String borrarProducto(Long id);
}

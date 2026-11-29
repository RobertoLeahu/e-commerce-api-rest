package com.api.producto.service;

import com.api.producto.dto.ProductoRequestDTO;
import com.api.producto.dto.ProductoResponseDTO;

import java.util.List;

public interface ProductoService {
    ProductoResponseDTO guardarProducto(ProductoRequestDTO productoRequestDTO);
    List<ProductoResponseDTO> obtenerProductos();
    ProductoResponseDTO obtenerProductoPorId(Long id);
    ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO productoRequestDTO);
    String borrarProducto(Long id);
}

package com.api.carrito.service;

import com.api.carrito.dto.ActualizarItemRequestDTO;
import com.api.carrito.dto.AgregarItemRequestDTO;
import com.api.carrito.dto.CarritoResponseDTO;

public interface CarritoService {
    CarritoResponseDTO obtenerCarrito();
    CarritoResponseDTO agregarProducto(AgregarItemRequestDTO request);
    CarritoResponseDTO actualizarCantidad(Long productoId, ActualizarItemRequestDTO request);
    CarritoResponseDTO eliminarProducto(Long productoId);
    String vaciarCarrito();
}

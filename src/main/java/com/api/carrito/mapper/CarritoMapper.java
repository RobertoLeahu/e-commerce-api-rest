package com.api.carrito.mapper;

import com.api.carrito.dto.CarritoResponseDTO;
import com.api.carrito.dto.ItemCarritoResponseDTO;
import com.api.carrito.model.Carrito;
import com.api.carrito.model.ItemCarrito;
import com.api.producto.model.Producto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class CarritoMapper {

    public CarritoResponseDTO toCarritoResponseDTO(Carrito carrito) {
        if (carrito == null) {
            return null;
        }

        List<ItemCarritoResponseDTO> itemsDTO = carrito.getItems() != null
                ? carrito.getItems().stream()
                        .map(this::toItemResponseDTO)
                        .filter(Objects::nonNull)
                        .toList()
                : Collections.emptyList();

        int totalProductos = itemsDTO.stream()
                .mapToInt(ItemCarritoResponseDTO::cantidad)
                .sum();

        BigDecimal totalPrecio = itemsDTO.stream()
                .map(ItemCarritoResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Long usuarioId = carrito.getUsuario() != null ? carrito.getUsuario().getId() : null;

        return new CarritoResponseDTO(
                carrito.getId(),
                usuarioId,
                itemsDTO,
                totalProductos,
                totalPrecio
        );
    }

    public ItemCarritoResponseDTO toItemResponseDTO(ItemCarrito itemCarrito) {
        if (itemCarrito == null || itemCarrito.getProducto() == null) {
            return null;
        }

        Producto producto = itemCarrito.getProducto();
        BigDecimal precioUnitario = producto.getPrecio() != null ? producto.getPrecio() : BigDecimal.ZERO;
        int cantidad = itemCarrito.getCantidad() != null ? itemCarrito.getCantidad() : 0;
        int stockDisponible = producto.getStock() != null ? producto.getStock() : 0;
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));

        return new ItemCarritoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getImagenUrl(),
                precioUnitario,
                cantidad,
                stockDisponible,
                subtotal
        );
    }
}

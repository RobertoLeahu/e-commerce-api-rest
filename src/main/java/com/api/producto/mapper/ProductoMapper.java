package com.api.producto.mapper;

import com.api.categoria.model.Categoria;
import com.api.producto.model.Producto;
import com.api.producto.dto.ProductoRequestDTO;
import com.api.producto.dto.ProductoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoResponseDTO toResponse(Producto producto) {
        if (producto == null) {
            return null;
        }

        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getImagenUrl(),
                producto.getCategoriaId().getNombre() != null ? producto.getCategoriaId().getNombre(): null
        );
    }

    public Producto toEntity(ProductoRequestDTO productoRequestDTO, Categoria categoria) {

        if (productoRequestDTO == null) {
            return null;
        }

        Producto producto = new Producto();
        producto.setNombre(productoRequestDTO.nombre());
        producto.setDescripcion(productoRequestDTO.descripcion());
        producto.setPrecio(productoRequestDTO.precio());
        producto.setStock(productoRequestDTO.stock());
        producto.setImagenUrl(productoRequestDTO.imagenUrl());
        producto.setCategoriaId(categoria);

        return producto;
    }
}
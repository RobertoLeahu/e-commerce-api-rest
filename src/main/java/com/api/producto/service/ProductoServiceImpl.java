package com.api.producto.service;

import com.api.categoria.model.Categoria;
import com.api.carrito.repository.CarritoRepository;
import com.api.producto.model.Producto;
import com.api.producto.dto.ProductoRequestDTO;
import com.api.producto.dto.ProductoResponseDTO;
import com.api.exceptions.CategoryNotFoundException;
import com.api.exceptions.ProductNotFoundException;
import com.api.producto.mapper.ProductoMapper;
import com.api.categoria.repository.CategoriaRepository;
import com.api.producto.repository.ProductoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final CategoriaRepository categoriaRepository;
    private final CarritoRepository carritoRepository;

    public ProductoServiceImpl(ProductoRepository productoRepository,
                               ProductoMapper productoMapper,
                               CategoriaRepository categoriaRepository,
                               CarritoRepository carritoRepository) {
        this.productoRepository = productoRepository;
        this.productoMapper = productoMapper;
        this.categoriaRepository = categoriaRepository;
        this.carritoRepository = carritoRepository;
    }

    @Caching(
            put = { @CachePut(value = "productos", key = "#result.id") },
            evict = { @CacheEvict(value = "listaProductos", allEntries = true) }
    )
    @Override
    public ProductoResponseDTO guardarProducto(ProductoRequestDTO productoRequestDTO) {
        Long categoriaId = productoRequestDTO.categoriaId();

        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new CategoryNotFoundException(categoriaId));

        Producto productoNuevo = productoMapper.toEntity(productoRequestDTO, categoria);
        Producto productoGuardado = productoRepository.save(productoNuevo);
        return productoMapper.toResponse(productoGuardado);
    }

    @Cacheable(value = "productos", key = "#id")
    @Override
    public ProductoResponseDTO obtenerProductoPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return productoMapper.toResponse(producto);
    }

    @Cacheable(value = "listaProductos", key = "'todos'")
    @Override
    public List<ProductoResponseDTO> obtenerProductos() {
        List<Producto> productos = productoRepository.findAll();
        return productos.stream()
                .map(productoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Caching(
            put = { @CachePut(value = "productos", key = "#id") },
            evict = { @CacheEvict(value = "listaProductos", allEntries = true) }
    )
    @Override
    public ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO productoRequestDTO) {
        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Long categoriaId = productoRequestDTO.categoriaId();
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new CategoryNotFoundException(categoriaId));

        productoExistente.setNombre(productoRequestDTO.nombre());
        productoExistente.setDescripcion(productoRequestDTO.descripcion());
        productoExistente.setPrecio(productoRequestDTO.precio());
        productoExistente.setStock(productoRequestDTO.stock());
        productoExistente.setImagenUrl(productoRequestDTO.imagenUrl());
        productoExistente.setCategoriaId(categoria);

        Producto productoActualizado = productoRepository.save(productoExistente);
        return productoMapper.toResponse(productoActualizado);
    }

    @Caching(evict = {
            @CacheEvict(value = "productos", key = "#id"),
            @CacheEvict(value = "listaProductos", allEntries = true)
    })
    @Transactional
    @Override
    public String borrarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }

        carritoRepository.deleteItemsByProductoId(id);
        productoRepository.deleteById(id);
        return "Producto con id " + id + " borrado correctamente";
    }
}

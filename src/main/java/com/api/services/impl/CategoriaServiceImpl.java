package com.api.services.impl;

import com.api.domain.models.Categoria;
import com.api.dto.request.CategoriaRequestDTO;
import com.api.dto.response.CategoriaResponseDTO;
import com.api.exceptions.CategoryNotFoundException;
import com.api.mapper.CategoriaMapper;
import com.api.repositories.CategoriaRepository;
import com.api.services.CategoriaService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository, CategoriaMapper categoriaMapper) {
        this.categoriaRepository = categoriaRepository;
        this.categoriaMapper = categoriaMapper;
    }

    @Cacheable(value = "listaCategorias", key = "'todas'")
    @Override
    public List<CategoriaResponseDTO> obtenerCategorias() {
        List<Categoria> categorias = categoriaRepository.findAll();
        return categorias.stream()
                .map(categoriaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "categorias", key = "#id")
    @Override
    public CategoriaResponseDTO obtenerCategoriaPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        return categoriaMapper.toResponse(categoria);
    }

    @CacheEvict(value = "listaCategorias", allEntries = true)
    @Override
    public CategoriaResponseDTO crearCategoria(CategoriaRequestDTO categoriaRequestDTO) {
        if (categoriaRepository.existsByNombre(categoriaRequestDTO.nombre())) {
            throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + categoriaRequestDTO.nombre());
        }

        Categoria categoria = categoriaMapper.toEntity(categoriaRequestDTO);
        Categoria categoriaGuardada = categoriaRepository.save(categoria);
        return categoriaMapper.toResponse(categoriaGuardada);
    }

    @Caching(
            put = { @CachePut(value = "categorias", key = "#id") },
            evict = { @CacheEvict(value = "listaCategorias", allEntries = true) }
    )
    @Override
    public CategoriaResponseDTO actualizarCategoria(Long id, CategoriaRequestDTO categoriaRequestDTO) {
        Categoria categoriaExistente = categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        if (categoriaRequestDTO.nombre() != null && !categoriaRequestDTO.nombre().equals(categoriaExistente.getNombre())) {
            if (categoriaRepository.existsByNombre(categoriaRequestDTO.nombre())) {
                throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + categoriaRequestDTO.nombre());
            }
            categoriaExistente.setNombre(categoriaRequestDTO.nombre());
        }

        if (categoriaRequestDTO.descripcion() != null) {
            categoriaExistente.setDescripcion(categoriaRequestDTO.descripcion());
        }

        Categoria categoriaActualizada = categoriaRepository.save(categoriaExistente);
        return categoriaMapper.toResponse(categoriaActualizada);
    }

    @Caching(evict = {
            @CacheEvict(value = "categorias", key = "#id"),
            @CacheEvict(value = "listaCategorias", allEntries = true)
    })
    @Override
    public String borrarCategoria(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        if (categoria.getProductos() != null && !categoria.getProductos().isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar la categoría porque tiene " + categoria.getProductos().size() + " productos asociados.");
        }

        categoriaRepository.deleteById(id);
        return "Categoría con id " + id + " borrada correctamente";
    }
}

package com.api.carrito.repository;

import com.api.carrito.model.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    @EntityGraph(attributePaths = {"items", "items.producto"})
    Optional<Carrito> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = {"items", "items.producto"})
    Optional<Carrito> findByUsuarioEmail(String email);
}

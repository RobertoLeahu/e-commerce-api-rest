package com.api.carrito.repository;

import com.api.carrito.model.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    @EntityGraph(attributePaths = {"items", "items.producto"})
    Optional<Carrito> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = {"items", "items.producto"})
    Optional<Carrito> findByUsuarioEmail(String email);

    @Modifying
    @Query("DELETE FROM ItemCarrito i WHERE i.producto.id = :productoId")
    void deleteItemsByProductoId(@Param("productoId") Long productoId);
}

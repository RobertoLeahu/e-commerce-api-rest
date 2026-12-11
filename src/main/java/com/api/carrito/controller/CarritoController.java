package com.api.carrito.controller;

import com.api.carrito.dto.ActualizarItemRequestDTO;
import com.api.carrito.dto.AgregarItemRequestDTO;
import com.api.carrito.dto.CarritoResponseDTO;
import com.api.carrito.service.CarritoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

        private final CarritoService carritoService;

        @GetMapping
        public ResponseEntity<CarritoResponseDTO> obtenerCarrito() {
                return ResponseEntity.ok(carritoService.obtenerCarrito());
        }

        @PostMapping("/items")
        public ResponseEntity<CarritoResponseDTO> agregarProducto(@Valid @RequestBody AgregarItemRequestDTO request) {
                return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.agregarProducto(request));
        }

        @PutMapping("/items/{productoId}")
        public ResponseEntity<CarritoResponseDTO> actualizarCantidad(
                        @PathVariable Long productoId,
                        @Valid @RequestBody ActualizarItemRequestDTO request) {
                return ResponseEntity.ok(carritoService.actualizarCantidad(productoId, request));
        }

        @DeleteMapping("/items/{productoId}")
        public ResponseEntity<CarritoResponseDTO> eliminarProducto(@PathVariable Long productoId) {
                return ResponseEntity.ok(carritoService.eliminarProducto(productoId));
        }

        @DeleteMapping
        public ResponseEntity<String> vaciarCarrito() {
                return ResponseEntity.ok(carritoService.vaciarCarrito());
        }
}

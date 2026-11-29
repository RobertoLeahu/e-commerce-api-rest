package com.api.direccion.controller;

import com.api.direccion.dto.DireccionRequestDTO;
import com.api.direccion.dto.DireccionResponseDTO;
import com.api.direccion.service.DireccionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
public class DireccionController {

    private final DireccionService direccionService;

    public DireccionController(DireccionService direccionService) {
        this.direccionService = direccionService;
    }

    @PostMapping("/{idUsuario}")
    public ResponseEntity<DireccionResponseDTO> crearDireccion(
            @PathVariable Long idUsuario,
            @Valid @RequestBody DireccionRequestDTO direccionRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(direccionService.crearDireccion(idUsuario, direccionRequestDTO));
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<DireccionResponseDTO>> obtenerDireccionesPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(direccionService.obtenerDireccionesPorUsuario(idUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DireccionResponseDTO> obtenerDireccionPorId(@PathVariable Long id) {
        return ResponseEntity.ok(direccionService.obtenerDireccionPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DireccionResponseDTO> actualizarDireccion(
            @PathVariable Long id,
            @Valid @RequestBody DireccionRequestDTO direccionRequestDTO) {
        return ResponseEntity.ok(direccionService.actualizarDireccion(id, direccionRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> borrarDireccion(@PathVariable Long id) {
        return ResponseEntity.ok(direccionService.borrarDireccion(id));
    }
}

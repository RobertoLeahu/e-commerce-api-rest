package com.api.carrito.service;

import com.api.carrito.dto.ActualizarItemRequestDTO;
import com.api.carrito.dto.AgregarItemRequestDTO;
import com.api.carrito.dto.CarritoResponseDTO;
import com.api.carrito.mapper.CarritoMapper;
import com.api.carrito.model.Carrito;
import com.api.carrito.model.ItemCarrito;
import com.api.carrito.repository.CarritoRepository;
import com.api.exceptions.CartItemNotFoundException;
import com.api.exceptions.InsufficientStockException;
import com.api.exceptions.ProductNotFoundException;
import com.api.exceptions.UserNotFoundException;
import com.api.producto.model.Producto;
import com.api.producto.repository.ProductoRepository;
import com.api.security.service.AuthorizationService;
import com.api.usuario.model.Usuario;
import com.api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CarritoServiceImpl implements CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarritoMapper carritoMapper;
    private final AuthorizationService authorizationService;

    @Override
    public CarritoResponseDTO obtenerCarrito() {
        Long usuarioId = obtenerUsuarioIdAutenticado();
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        return carritoMapper.toCarritoResponseDTO(carrito);
    }

    @Override
    public CarritoResponseDTO agregarProducto(AgregarItemRequestDTO request) {
        Long usuarioId = obtenerUsuarioIdAutenticado();
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new ProductNotFoundException(request.productoId()));

        Carrito carrito = obtenerOCrearCarrito(usuarioId);

        ItemCarrito itemExistente = carrito.getItems().stream()
                .filter(item -> item.getProducto().getId().equals(producto.getId()))
                .findFirst()
                .orElse(null);

        int cantidadFinal = (itemExistente != null ? itemExistente.getCantidad() : 0) + request.cantidad();
        validarStock(producto, cantidadFinal);

        if (itemExistente != null) {
            itemExistente.setCantidad(cantidadFinal);
        } else {
            ItemCarrito nuevoItem = ItemCarrito.builder()
                    .producto(producto)
                    .cantidad(cantidadFinal)
                    .build();
            carrito.agregarItem(nuevoItem);
        }

        carrito.setFechaActualizacion(LocalDateTime.now());
        Carrito carritoActualizado = carritoRepository.save(carrito);
        return carritoMapper.toCarritoResponseDTO(carritoActualizado);
    }

    @Override
    public CarritoResponseDTO actualizarCantidad(Long productoId, ActualizarItemRequestDTO request) {
        Long usuarioId = obtenerUsuarioIdAutenticado();
        Carrito carrito = obtenerCarritoExistente(usuarioId, productoId);
        ItemCarrito item = buscarItemEnCarrito(carrito, productoId);

        validarStock(item.getProducto(), request.cantidad());

        item.setCantidad(request.cantidad());
        carrito.setFechaActualizacion(LocalDateTime.now());
        Carrito carritoActualizado = carritoRepository.save(carrito);
        return carritoMapper.toCarritoResponseDTO(carritoActualizado);
    }

    @Override
    public CarritoResponseDTO eliminarProducto(Long productoId) {
        Long usuarioId = obtenerUsuarioIdAutenticado();
        Carrito carrito = obtenerCarritoExistente(usuarioId, productoId);
        ItemCarrito item = buscarItemEnCarrito(carrito, productoId);

        carrito.eliminarItem(item);
        carrito.setFechaActualizacion(LocalDateTime.now());
        Carrito carritoActualizado = carritoRepository.save(carrito);
        return carritoMapper.toCarritoResponseDTO(carritoActualizado);
    }

    @Override
    public String vaciarCarrito() {
        Long usuarioId = obtenerUsuarioIdAutenticado();
        carritoRepository.findByUsuarioId(usuarioId).ifPresent(carrito -> {
            carrito.getItems().clear();
            carrito.setFechaActualizacion(LocalDateTime.now());
            carritoRepository.save(carrito);
        });
        return "Carrito vaciado correctamente";
    }

    private Long obtenerUsuarioIdAutenticado() {
        return authorizationService.getAuthenticatedUser().getUsuario().getId();
    }

    private Carrito obtenerOCrearCarrito(Long usuarioId) {
        return carritoRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> {
                    Usuario usuario = usuarioRepository.findById(usuarioId)
                            .orElseThrow(() -> new UserNotFoundException(usuarioId));
                    Carrito nuevoCarrito = Carrito.builder()
                            .usuario(usuario)
                            .build();
                    return carritoRepository.save(nuevoCarrito);
                });
    }

    private Carrito obtenerCarritoExistente(Long usuarioId, Long productoId) {
        return carritoRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new CartItemNotFoundException(productoId));
    }

    private ItemCarrito buscarItemEnCarrito(Carrito carrito, Long productoId) {
        return carrito.getItems().stream()
                .filter(item -> item.getProducto().getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(productoId));
    }

    private void validarStock(Producto producto, int cantidadSolicitada) {
        if (cantidadSolicitada > producto.getStock()) {
            throw new InsufficientStockException(producto.getNombre(), producto.getStock(), cantidadSolicitada);
        }
    }
}

package com.api.usuario.service;

import com.api.usuario.dto.UsuarioRequestDTO;
import com.api.usuario.dto.UsuarioResponseDTO;

import java.util.List;

public interface UsuarioService {
    UsuarioResponseDTO crearUsuarioCliente(UsuarioRequestDTO usuarioRequestDTO);
    List<UsuarioResponseDTO> mostrarUsuarios();
    UsuarioResponseDTO mostrarUsuariosPorId(Long id);
    String borrarUsuario(Long id);
}

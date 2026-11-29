package com.api.usuario.mapper;

import com.api.usuario.dto.UsuarioRequestDTO;
import com.api.usuario.dto.UsuarioResponseDTO;
import com.api.usuario.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponseDTO toResponse(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getRol()
        );
    }

    public Usuario toEntity(UsuarioRequestDTO usuarioRequestDTO) {
        if (usuarioRequestDTO == null) {
            return null;
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(usuarioRequestDTO.email());
        usuario.setPassword(usuarioRequestDTO.password());

        return usuario;
    }
}

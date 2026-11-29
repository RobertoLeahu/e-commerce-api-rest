package com.api.perfil.mapper;

import com.api.domain.models.Usuario;
import com.api.perfil.dto.PerfilRequestDTO;
import com.api.perfil.dto.PerfilResponseDTO;
import com.api.perfil.model.Perfil;
import org.springframework.stereotype.Component;

@Component
public class PerfilMapper {

    public Perfil toEntity(PerfilRequestDTO perfilRequestDTO, Usuario usuario) {

        if (perfilRequestDTO == null) {
            return null;
        }

        Perfil perfil = new Perfil();
        perfil.setNombre(perfilRequestDTO.nombre());
        perfil.setApellido(perfilRequestDTO.apellido());
        perfil.setTelefono(perfilRequestDTO.telefono());
        perfil.setUsuario(usuario);

        return perfil;
    }

    public PerfilResponseDTO toResponse(Perfil perfil) {

        if (perfil == null) {
            return null;
        }

        return new PerfilResponseDTO(
                perfil.getId(),
                perfil.getNombre(),
                perfil.getApellido(),
                perfil.getTelefono(),
                perfil.getUsuario() != null ? perfil.getUsuario().getId() : null
        );
    }
}

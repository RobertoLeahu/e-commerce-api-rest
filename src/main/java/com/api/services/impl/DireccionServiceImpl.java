package com.api.services.impl;

import com.api.domain.models.Direccion;
import com.api.domain.models.Usuario;
import com.api.dto.request.DireccionRequestDTO;
import com.api.dto.response.DireccionResponseDTO;
import com.api.exceptions.AddressNotFoundException;
import com.api.exceptions.UserNotFoundException;
import com.api.mapper.DireccionMapper;
import com.api.repositories.DireccionRepository;
import com.api.repositories.UsuarioRepository;
import com.api.services.DireccionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DireccionServiceImpl implements DireccionService {

    private final DireccionRepository direccionRepository;
    private final DireccionMapper direccionMapper;
    private final UsuarioRepository usuarioRepository;

    public DireccionServiceImpl(DireccionRepository direccionRepository, DireccionMapper direccionMapper, UsuarioRepository usuarioRepository) {
        this.direccionRepository = direccionRepository;
        this.direccionMapper = direccionMapper;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public DireccionResponseDTO crearDireccion(Long idUsuario, DireccionRequestDTO direccionRequestDTO) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UserNotFoundException(idUsuario));

        Direccion direccion = direccionMapper.toEntity(direccionRequestDTO, usuario);
        Direccion direccionGuardada = direccionRepository.save(direccion);

        return direccionMapper.toResponse(direccionGuardada);
    }

    @Override
    public List<DireccionResponseDTO> obtenerDireccionesPorUsuario(Long idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new UserNotFoundException(idUsuario);
        }

        List<Direccion> direcciones = direccionRepository.findByUsuarioId(idUsuario);
        return direcciones.stream()
                .map(direccionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DireccionResponseDTO obtenerDireccionPorId(Long id) {
        Direccion direccion = direccionRepository.findById(id)
                .orElseThrow(() -> new AddressNotFoundException(id));

        return direccionMapper.toResponse(direccion);
    }

    @Override
    public DireccionResponseDTO actualizarDireccion(Long id, DireccionRequestDTO direccionRequestDTO) {
        Direccion direccionExistente = direccionRepository.findById(id)
                .orElseThrow(() -> new AddressNotFoundException(id));

        direccionExistente.setTitulo(direccionRequestDTO.titulo());
        direccionExistente.setCalle(direccionRequestDTO.calle());
        direccionExistente.setCiudad(direccionRequestDTO.ciudad());
        direccionExistente.setProvincia(direccionRequestDTO.provincia());
        direccionExistente.setCodigoPostal(direccionRequestDTO.codigoPostal());
        direccionExistente.setPais(direccionRequestDTO.pais());

        Direccion direccionActualizada = direccionRepository.save(direccionExistente);
        return direccionMapper.toResponse(direccionActualizada);
    }

    @Override
    public String borrarDireccion(Long id) {
        if (!direccionRepository.existsById(id)) {
            throw new AddressNotFoundException(id);
        }

        direccionRepository.deleteById(id);
        return "Dirección con id " + id + " borrada correctamente";
    }
}

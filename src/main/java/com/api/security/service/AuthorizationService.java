package com.api.security.service;

import com.api.usuario.model.Rol;
import com.api.usuario.model.Usuario;
import com.api.security.SecurityUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {

    public SecurityUser getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof SecurityUser securityUser)) {
            throw new AccessDeniedException("Usuario no autenticado");
        }
        return securityUser;
    }

    public Usuario getAuthenticatedUsuario() {
        return getAuthenticatedUser().getUsuario();
    }

    public boolean isAdmin() {
        return getAuthenticatedUser().getUsuario().getRol() == Rol.ADMIN;
    }

    public void verificarPropietarioOAdmin(Long idUsuario) {
        SecurityUser current = getAuthenticatedUser();
        if (current.getUsuario().getRol() == Rol.ADMIN) {
            return;
        }
        if (!current.getUsuario().getId().equals(idUsuario)) {
            throw new AccessDeniedException("No tienes permisos para acceder o modificar los datos de otro usuario.");
        }
    }
}

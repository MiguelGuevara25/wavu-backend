package com.encodev.reservaswavu.shared.security;

import com.encodev.reservaswavu.usuario.Usuario;
import com.encodev.reservaswavu.usuario.UsuarioDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioActualProvider {

    public Usuario obtenerUsuarioActual() {
        UsuarioDetails details = (UsuarioDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        return details.getUsuario();
    }

    public Long obtenerBusinessIdActual() {
        Usuario usuario = obtenerUsuarioActual();
        return usuario.getBusiness() != null ? usuario.getBusiness().getId() : null;
    }
}
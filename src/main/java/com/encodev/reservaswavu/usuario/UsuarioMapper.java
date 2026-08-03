package com.encodev.reservaswavu.usuario;

import com.encodev.reservaswavu.usuario.dto.UsuarioResponse;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.getBusiness() != null ? usuario.getBusiness().getId() : null,
                usuario.getProfessional() != null ? usuario.getProfessional().getId() : null,
                usuario.getActivo(),
                usuario.getFechaCreacion()
        );
    }
}

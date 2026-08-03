package com.encodev.reservaswavu.usuario.dto;

import com.encodev.reservaswavu.usuario.Rol;
import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String email,
        Rol rol,
        Long businessId,
        Long professionalId,
        Boolean activo,
        LocalDateTime fechaCreacion
) {}

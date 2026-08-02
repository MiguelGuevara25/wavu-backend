package com.encodev.reservaswavu.business.dto;

import java.time.LocalDateTime;

public record BusinessResponse(
        Long id,
        String nombre,
        String telefonoWhatsapp,
        String direccion,
        String zonaHoraria,
        Boolean activo,
        LocalDateTime fechaCreacion
) {}
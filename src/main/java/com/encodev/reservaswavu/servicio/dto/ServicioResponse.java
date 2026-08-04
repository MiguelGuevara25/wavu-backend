package com.encodev.reservaswavu.servicio.dto;

import java.math.BigDecimal;

public record ServicioResponse(
        Long id,
        String nombre,
        Integer duracionMinutos,
        BigDecimal precio,
        Boolean activo,
        Long businessId
) {}

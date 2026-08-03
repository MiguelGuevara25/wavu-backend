package com.encodev.reservaswavu.professional.dto;

import java.time.LocalDateTime;

public record ProfessionalResponse(
        Long id,
        String nombre,
        Boolean activo,
        Long businessId,
        LocalDateTime fechaCreacion
) {}

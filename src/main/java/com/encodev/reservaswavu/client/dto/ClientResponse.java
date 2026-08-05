package com.encodev.reservaswavu.client.dto;

import java.time.LocalDateTime;

public record ClientResponse(
        Long id,
        String nombre,
        String telefono,
        Long businessId,
        LocalDateTime fechaCreacion
) {}
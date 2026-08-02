package com.encodev.reservaswavu.business.dto;

import jakarta.validation.constraints.NotBlank;

public record BusinessRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El teléfono de WhatsApp es obligatorio")
        String telefonoWhatsapp,

        String direccion,
        String zonaHoraria
) {}

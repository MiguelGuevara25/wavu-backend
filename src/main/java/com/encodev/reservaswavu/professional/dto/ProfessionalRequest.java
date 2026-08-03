package com.encodev.reservaswavu.professional.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfessionalRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre
) {}

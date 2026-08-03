package com.encodev.reservaswavu.usuario.dto;

import com.encodev.reservaswavu.usuario.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearUsuarioRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @NotBlank(message = "El password es obligatorio")
        String password,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        Long businessId,      // obligatorio si rol = ADMIN o PROFESIONAL
        Long professionalId   // obligatorio solo si rol = PROFESIONAL
) {}
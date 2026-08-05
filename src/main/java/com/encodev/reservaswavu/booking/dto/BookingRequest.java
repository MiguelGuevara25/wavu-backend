package com.encodev.reservaswavu.booking.dto;

import com.encodev.reservaswavu.booking.CanalOrigen;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(
        @NotNull(message = "El servicio es obligatorio")
        Long servicioId,

        @NotNull(message = "El profesional es obligatorio")
        Long professionalId,

        @NotNull(message = "El cliente es obligatorio")
        Long clientId,

        @NotNull(message = "La fecha y hora de inicio son obligatorias")
        LocalDateTime fechaHoraInicio,

        @NotNull(message = "El canal de origen es obligatorio")
        CanalOrigen canalOrigen
) {}

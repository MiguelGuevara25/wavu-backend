package com.encodev.reservaswavu.horario.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleExceptionRequest(
        @NotNull(message = "El profesional es obligatorio")
        Long professionalId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull(message = "Debe indicar si está disponible ese día")
        Boolean disponible,

        LocalTime horaInicioCustom,
        LocalTime horaFinCustom
) {}

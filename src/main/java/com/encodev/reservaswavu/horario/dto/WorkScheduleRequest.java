package com.encodev.reservaswavu.horario.dto;

import com.encodev.reservaswavu.horario.DiaSemana;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record WorkScheduleRequest(
        @NotNull(message = "El profesional es obligatorio")
        Long professionalId,

        @NotNull(message = "El día de la semana es obligatorio")
        DiaSemana diaSemana,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin
) {}

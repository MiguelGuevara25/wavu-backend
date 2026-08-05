package com.encodev.reservaswavu.horario.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleExceptionResponse(
        Long id,
        Long professionalId,
        LocalDate fecha,
        Boolean disponible,
        LocalTime horaInicioCustom,
        LocalTime horaFinCustom
) {}
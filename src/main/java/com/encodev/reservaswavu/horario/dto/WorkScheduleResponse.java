package com.encodev.reservaswavu.horario.dto;

import com.encodev.reservaswavu.horario.DiaSemana;
import java.time.LocalTime;

public record WorkScheduleResponse(
        Long id,
        Long professionalId,
        DiaSemana diaSemana,
        LocalTime horaInicio,
        LocalTime horaFin
) {}
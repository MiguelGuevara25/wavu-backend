package com.encodev.reservaswavu.booking.dto;

import com.encodev.reservaswavu.booking.CanalOrigen;
import com.encodev.reservaswavu.booking.EstadoReserva;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long businessId,
        Long servicioId,
        Long professionalId,
        Long clientId,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        EstadoReserva estado,
        CanalOrigen canalOrigen
) {}

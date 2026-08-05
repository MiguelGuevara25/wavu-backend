package com.encodev.reservaswavu.booking;

import com.encodev.reservaswavu.booking.dto.BookingRequest;
import com.encodev.reservaswavu.booking.dto.BookingResponse;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingService {
    BookingResponse crear(BookingRequest request);
    List<BookingResponse> listarDeMiNegocio();
    List<LocalTime> consultarDisponibilidad(Long professionalId, LocalDate fecha, Long servicioId);
    BookingResponse cancelar(Long id);
}

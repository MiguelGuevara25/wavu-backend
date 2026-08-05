package com.encodev.reservaswavu.booking;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.client.Client;
import com.encodev.reservaswavu.professional.Professional;
import com.encodev.reservaswavu.servicio.Servicio;
import com.encodev.reservaswavu.booking.dto.BookingRequest;
import com.encodev.reservaswavu.booking.dto.BookingResponse;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public Booking toEntity(BookingRequest request, Business business, Servicio servicio,
                            Professional professional, Client client) {
        return Booking.builder()
                .business(business)
                .servicio(servicio)
                .professional(professional)
                .client(client)
                .fechaHoraInicio(request.fechaHoraInicio())
                .fechaHoraFin(request.fechaHoraInicio().plusMinutes(servicio.getDuracionMinutos()))
                .canalOrigen(request.canalOrigen())
                .build();
    }

    public BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBusiness().getId(),
                booking.getServicio().getId(),
                booking.getProfessional().getId(),
                booking.getClient().getId(),
                booking.getFechaHoraInicio(),
                booking.getFechaHoraFin(),
                booking.getEstado(),
                booking.getCanalOrigen()
        );
    }
}

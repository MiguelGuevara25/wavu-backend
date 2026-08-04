package com.encodev.reservaswavu.servicio;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.servicio.dto.ServicioRequest;
import com.encodev.reservaswavu.servicio.dto.ServicioResponse;
import org.springframework.stereotype.Component;

@Component
public class ServicioMapper {

    public Servicio toEntity(ServicioRequest request, Business business) {
        return Servicio.builder()
                .nombre(request.nombre())
                .duracionMinutos(request.duracionMinutos())
                .precio(request.precio())
                .business(business)
                .build();
    }

    public ServicioResponse toResponse(Servicio servicio) {
        return new ServicioResponse(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDuracionMinutos(),
                servicio.getPrecio(),
                servicio.getActivo(),
                servicio.getBusiness().getId()
        );
    }
}
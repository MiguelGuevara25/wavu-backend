package com.encodev.reservaswavu.business;

import com.encodev.reservaswavu.business.dto.BusinessRequest;
import com.encodev.reservaswavu.business.dto.BusinessResponse;
import org.springframework.stereotype.Component;

@Component
public class BusinessMapper {

    public Business toEntity(BusinessRequest request) {
        return Business.builder()
                .nombre(request.nombre())
                .telefonoWhatsapp(request.telefonoWhatsapp())
                .direccion(request.direccion())
                .zonaHoraria(request.zonaHoraria() != null ? request.zonaHoraria() : "America/Lima")
                .build();
    }

    public BusinessResponse toResponse(Business business) {
        return new BusinessResponse(
                business.getId(),
                business.getNombre(),
                business.getTelefonoWhatsapp(),
                business.getDireccion(),
                business.getZonaHoraria(),
                business.getActivo(),
                business.getFechaCreacion()
        );
    }
}
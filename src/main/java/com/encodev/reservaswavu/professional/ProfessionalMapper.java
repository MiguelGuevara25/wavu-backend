package com.encodev.reservaswavu.professional;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.professional.dto.ProfessionalRequest;
import com.encodev.reservaswavu.professional.dto.ProfessionalResponse;
import org.springframework.stereotype.Component;

@Component
public class ProfessionalMapper {

    public Professional toEntity(ProfessionalRequest request, Business business) {
        return Professional.builder()
                .nombre(request.nombre())
                .business(business)
                .build();
    }

    public ProfessionalResponse toResponse(Professional professional) {
        return new ProfessionalResponse(
                professional.getId(),
                professional.getNombre(),
                professional.getActivo(),
                professional.getBusiness().getId(),
                professional.getFechaCreacion()
        );
    }
}

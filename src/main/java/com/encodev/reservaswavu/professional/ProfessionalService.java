package com.encodev.reservaswavu.professional;

import com.encodev.reservaswavu.professional.dto.ProfessionalRequest;
import com.encodev.reservaswavu.professional.dto.ProfessionalResponse;
import java.util.List;

public interface ProfessionalService {
    ProfessionalResponse crear(ProfessionalRequest request);
    ProfessionalResponse obtenerPorId(Long id);
    List<ProfessionalResponse> listarDeMiNegocio();
}

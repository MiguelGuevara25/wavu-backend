package com.encodev.reservaswavu.professional;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.business.BusinessRepository;
import com.encodev.reservaswavu.professional.dto.ProfessionalRequest;
import com.encodev.reservaswavu.professional.dto.ProfessionalResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.shared.security.UsuarioActualProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfessionalServiceImpl implements ProfessionalService {

    private final ProfessionalRepository professionalRepository;
    private final BusinessRepository businessRepository;
    private final ProfessionalMapper professionalMapper;
    private final UsuarioActualProvider usuarioActualProvider;

    @Override
    public ProfessionalResponse crear(ProfessionalRequest request) {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Negocio no encontrado con id: " + businessId));

        Professional professional = professionalMapper.toEntity(request, business);
        Professional guardado = professionalRepository.save(professional);
        return professionalMapper.toResponse(guardado);
    }

    @Override
    public ProfessionalResponse obtenerPorId(Long id) {
        Professional professional = professionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profesional no encontrado con id: " + id));

        // Verificación extra de seguridad: aunque encontremos el profesional por id,
        // confirmamos que pertenece al negocio del usuario que está preguntando.
        // Sin esto, un ADMIN podría adivinar ids de otros negocios y ver sus datos.
        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!professional.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException("Profesional no encontrado con id: " + id);
        }

        return professionalMapper.toResponse(professional);
    }

    @Override
    public List<ProfessionalResponse> listarDeMiNegocio() {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();
        return professionalRepository.findByBusinessId(businessId).stream()
                .map(professionalMapper::toResponse)
                .toList();
    }
}
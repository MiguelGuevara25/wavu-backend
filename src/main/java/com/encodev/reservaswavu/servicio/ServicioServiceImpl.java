package com.encodev.reservaswavu.servicio;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.business.BusinessRepository;
import com.encodev.reservaswavu.servicio.dto.ServicioRequest;
import com.encodev.reservaswavu.servicio.dto.ServicioResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.shared.security.UsuarioActualProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicioServiceImpl implements ServicioService {

    private final ServicioRepository servicioRepository;
    private final BusinessRepository businessRepository;
    private final ServicioMapper servicioMapper;
    private final UsuarioActualProvider usuarioActualProvider;

    @Override
    public ServicioResponse crear(ServicioRequest request) {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Negocio no encontrado con id: " + businessId));

        Servicio servicio = servicioMapper.toEntity(request, business);
        Servicio guardado = servicioRepository.save(servicio);
        return servicioMapper.toResponse(guardado);
    }

    @Override
    public ServicioResponse obtenerPorId(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con id: " + id));

        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!servicio.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException("Servicio no encontrado con id: " + id);
        }

        return servicioMapper.toResponse(servicio);
    }

    @Override
    public List<ServicioResponse> listarDeMiNegocio() {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();
        return servicioRepository.findByBusinessId(businessId).stream()
                .map(servicioMapper::toResponse)
                .toList();
    }
}

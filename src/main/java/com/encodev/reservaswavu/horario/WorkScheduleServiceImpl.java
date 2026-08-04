package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.professional.Professional;
import com.encodev.reservaswavu.professional.ProfessionalRepository;
import com.encodev.reservaswavu.horario.dto.WorkScheduleRequest;
import com.encodev.reservaswavu.horario.dto.WorkScheduleResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.shared.security.UsuarioActualProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkScheduleServiceImpl implements WorkScheduleService {

    private final WorkScheduleRepository workScheduleRepository;
    private final ProfessionalRepository professionalRepository;
    private final WorkScheduleMapper workScheduleMapper;
    private final UsuarioActualProvider usuarioActualProvider;

    @Override
    public WorkScheduleResponse crear(WorkScheduleRequest request) {
        Professional professional = professionalRepository.findById(request.professionalId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profesional no encontrado con id: " + request.professionalId()));

        // Verificación anti-IDOR: el profesional debe pertenecer al negocio
        // de quien hace la petición, aunque el id venga del cliente.
        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!professional.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException(
                    "Profesional no encontrado con id: " + request.professionalId());
        }

        if (!request.horaFin().isAfter(request.horaInicio())) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio");
        }

        WorkSchedule workSchedule = workScheduleMapper.toEntity(request, professional);
        WorkSchedule guardado = workScheduleRepository.save(workSchedule);
        return workScheduleMapper.toResponse(guardado);
    }

    @Override
    public List<WorkScheduleResponse> listarPorProfesional(Long professionalId) {
        Professional professional = professionalRepository.findById(professionalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profesional no encontrado con id: " + professionalId));

        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!professional.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException("Profesional no encontrado con id: " + professionalId);
        }

        return workScheduleRepository.findByProfessionalId(professionalId).stream()
                .map(workScheduleMapper::toResponse)
                .toList();
    }
}

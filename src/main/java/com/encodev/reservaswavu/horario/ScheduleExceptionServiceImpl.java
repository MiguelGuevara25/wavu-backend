package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.professional.Professional;
import com.encodev.reservaswavu.professional.ProfessionalRepository;
import com.encodev.reservaswavu.horario.dto.ScheduleExceptionRequest;
import com.encodev.reservaswavu.horario.dto.ScheduleExceptionResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.shared.security.UsuarioActualProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleExceptionServiceImpl implements ScheduleExceptionService {

    private final ScheduleExceptionRepository scheduleExceptionRepository;
    private final ProfessionalRepository professionalRepository;
    private final ScheduleExceptionMapper scheduleExceptionMapper;
    private final UsuarioActualProvider usuarioActualProvider;

    @Override
    public ScheduleExceptionResponse crear(ScheduleExceptionRequest request) {
        Professional professional = professionalRepository.findById(request.professionalId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profesional no encontrado con id: " + request.professionalId()));

        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!professional.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException(
                    "Profesional no encontrado con id: " + request.professionalId());
        }

        // Regla de negocio: si está disponible con horario custom, las horas
        // son obligatorias y deben ser coherentes. Si NO está disponible
        // (día libre completo), no tiene sentido que traiga horas.
        if (Boolean.TRUE.equals(request.disponible())) {
            if (request.horaInicioCustom() == null || request.horaFinCustom() == null) {
                throw new IllegalArgumentException(
                        "Si el día está disponible con horario especial, debe indicar hora de inicio y fin");
            }
            if (!request.horaFinCustom().isAfter(request.horaInicioCustom())) {
                throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio");
            }
        }

        // La restricción UNIQUE(professional_id, fecha) de la base de datos ya
        // impide duplicados a nivel de datos, pero validamos antes para dar un
        // mensaje de error claro en vez de un error crudo de base de datos.
        boolean yaExiste = scheduleExceptionRepository
                .findByProfessionalIdAndFecha(request.professionalId(), request.fecha())
                .isPresent();
        if (yaExiste) {
            throw new IllegalArgumentException(
                    "Ya existe una excepción registrada para ese profesional en esa fecha");
        }

        ScheduleException exception = scheduleExceptionMapper.toEntity(request, professional);
        ScheduleException guardado = scheduleExceptionRepository.save(exception);
        return scheduleExceptionMapper.toResponse(guardado);
    }

    @Override
    public List<ScheduleExceptionResponse> listarPorProfesional(Long professionalId) {
        Professional professional = professionalRepository.findById(professionalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profesional no encontrado con id: " + professionalId));

        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!professional.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException("Profesional no encontrado con id: " + professionalId);
        }

        return scheduleExceptionRepository.findByProfessionalId(professionalId).stream()
                .map(scheduleExceptionMapper::toResponse)
                .toList();
    }
}

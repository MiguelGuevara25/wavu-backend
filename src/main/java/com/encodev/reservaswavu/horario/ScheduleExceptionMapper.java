package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.horario.dto.ScheduleExceptionRequest;
import com.encodev.reservaswavu.horario.dto.ScheduleExceptionResponse;
import com.encodev.reservaswavu.professional.Professional;
import org.springframework.stereotype.Component;

@Component
public class ScheduleExceptionMapper {

    public ScheduleException toEntity(ScheduleExceptionRequest request, Professional professional) {
        return ScheduleException.builder()
                .professional(professional)
                .fecha(request.fecha())
                .disponible(request.disponible())
                .horaInicioCustom(request.horaInicioCustom())
                .horaFinCustom(request.horaFinCustom())
                .build();
    }

    public ScheduleExceptionResponse toResponse(ScheduleException exception) {
        return new ScheduleExceptionResponse(
                exception.getId(),
                exception.getProfessional().getId(),
                exception.getFecha(),
                exception.getDisponible(),
                exception.getHoraInicioCustom(),
                exception.getHoraFinCustom()
        );
    }
}

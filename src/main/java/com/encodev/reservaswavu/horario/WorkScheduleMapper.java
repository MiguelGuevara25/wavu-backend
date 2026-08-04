package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.horario.dto.WorkScheduleRequest;
import com.encodev.reservaswavu.horario.dto.WorkScheduleResponse;
import com.encodev.reservaswavu.professional.Professional;
import org.springframework.stereotype.Component;

@Component
public class WorkScheduleMapper {

    public WorkSchedule toEntity(WorkScheduleRequest request, Professional professional) {
        return WorkSchedule.builder()
                .professional(professional)
                .diaSemana(request.diaSemana())
                .horaInicio(request.horaInicio())
                .horaFin(request.horaFin())
                .build();
    }

    public WorkScheduleResponse toResponse(WorkSchedule workSchedule) {
        return new WorkScheduleResponse(
                workSchedule.getId(),
                workSchedule.getProfessional().getId(),
                workSchedule.getDiaSemana(),
                workSchedule.getHoraInicio(),
                workSchedule.getHoraFin()
        );
    }
}
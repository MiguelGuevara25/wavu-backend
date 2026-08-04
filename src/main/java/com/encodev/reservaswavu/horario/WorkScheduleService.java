package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.horario.dto.WorkScheduleRequest;
import com.encodev.reservaswavu.horario.dto.WorkScheduleResponse;
import java.util.List;

public interface WorkScheduleService {
    WorkScheduleResponse crear(WorkScheduleRequest request);
    List<WorkScheduleResponse> listarPorProfesional(Long professionalId);
}
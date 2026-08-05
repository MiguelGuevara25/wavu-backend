package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.horario.dto.ScheduleExceptionRequest;
import com.encodev.reservaswavu.horario.dto.ScheduleExceptionResponse;
import java.util.List;

public interface ScheduleExceptionService {
    ScheduleExceptionResponse crear(ScheduleExceptionRequest request);
    List<ScheduleExceptionResponse> listarPorProfesional(Long professionalId);
}
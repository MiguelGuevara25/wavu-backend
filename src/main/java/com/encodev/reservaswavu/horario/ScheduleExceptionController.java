package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.horario.dto.ScheduleExceptionRequest;
import com.encodev.reservaswavu.horario.dto.ScheduleExceptionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/excepciones-horario")
@RequiredArgsConstructor
public class ScheduleExceptionController {

    private final ScheduleExceptionService scheduleExceptionService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ScheduleExceptionResponse> crear(@Valid @RequestBody ScheduleExceptionRequest request) {
        ScheduleExceptionResponse creado = scheduleExceptionService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping("/profesional/{professionalId}")
    public ResponseEntity<List<ScheduleExceptionResponse>> listarPorProfesional(@PathVariable Long professionalId) {
        return ResponseEntity.ok(scheduleExceptionService.listarPorProfesional(professionalId));
    }
}

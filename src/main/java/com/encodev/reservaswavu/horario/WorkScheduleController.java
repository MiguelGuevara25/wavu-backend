package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.horario.dto.WorkScheduleRequest;
import com.encodev.reservaswavu.horario.dto.WorkScheduleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
public class WorkScheduleController {

    private final WorkScheduleService workScheduleService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<WorkScheduleResponse> crear(@Valid @RequestBody WorkScheduleRequest request) {
        WorkScheduleResponse creado = workScheduleService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping("/profesional/{professionalId}")
    public ResponseEntity<List<WorkScheduleResponse>> listarPorProfesional(@PathVariable Long professionalId) {
        return ResponseEntity.ok(workScheduleService.listarPorProfesional(professionalId));
    }
}

package com.encodev.reservaswavu.professional;

import com.encodev.reservaswavu.professional.dto.ProfessionalRequest;
import com.encodev.reservaswavu.professional.dto.ProfessionalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/professionals")
@RequiredArgsConstructor
public class ProfessionalController {

    private final ProfessionalService professionalService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProfessionalResponse> crear(@Valid @RequestBody ProfessionalRequest request) {
        ProfessionalResponse creado = professionalService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping("/{id}")
    public ResponseEntity<ProfessionalResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(professionalService.obtenerPorId(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping
    public ResponseEntity<List<ProfessionalResponse>> listarDeMiNegocio() {
        return ResponseEntity.ok(professionalService.listarDeMiNegocio());
    }
}

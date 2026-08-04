package com.encodev.reservaswavu.servicio;

import com.encodev.reservaswavu.servicio.dto.ServicioRequest;
import com.encodev.reservaswavu.servicio.dto.ServicioResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
public class ServicioController {

    private final ServicioService servicioService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ServicioResponse> crear(@Valid @RequestBody ServicioRequest request) {
        ServicioResponse creado = servicioService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping("/{id}")
    public ResponseEntity<ServicioResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(servicioService.obtenerPorId(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping
    public ResponseEntity<List<ServicioResponse>> listarDeMiNegocio() {
        return ResponseEntity.ok(servicioService.listarDeMiNegocio());
    }
}

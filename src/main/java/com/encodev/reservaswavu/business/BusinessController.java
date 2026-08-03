package com.encodev.reservaswavu.business;

import com.encodev.reservaswavu.business.dto.BusinessRequest;
import com.encodev.reservaswavu.business.dto.BusinessResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<BusinessResponse> crear(@Valid @RequestBody BusinessRequest request) {
        BusinessResponse creado = businessService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<BusinessResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(businessService.obtenerPorId(id));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<List<BusinessResponse>> listarTodos() {
        return ResponseEntity.ok(businessService.listarTodos());
    }
}
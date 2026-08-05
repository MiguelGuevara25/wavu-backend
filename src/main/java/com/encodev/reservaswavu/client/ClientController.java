package com.encodev.reservaswavu.client;

import com.encodev.reservaswavu.client.dto.ClientRequest;
import com.encodev.reservaswavu.client.dto.ClientResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @PostMapping
    public ResponseEntity<ClientResponse> crear(@Valid @RequestBody ClientRequest request) {
        ClientResponse creado = clientService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping
    public ResponseEntity<List<ClientResponse>> listarDeMiNegocio() {
        return ResponseEntity.ok(clientService.listarDeMiNegocio());
    }
}

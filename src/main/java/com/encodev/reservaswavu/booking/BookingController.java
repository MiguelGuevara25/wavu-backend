package com.encodev.reservaswavu.booking;

import com.encodev.reservaswavu.booking.dto.BookingRequest;
import com.encodev.reservaswavu.booking.dto.BookingResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @PostMapping
    public ResponseEntity<BookingResponse> crear(@Valid @RequestBody BookingRequest request) {
        BookingResponse creado = bookingService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping
    public ResponseEntity<List<BookingResponse>> listarDeMiNegocio() {
        return ResponseEntity.ok(bookingService.listarDeMiNegocio());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @GetMapping("/disponibilidad")
    public ResponseEntity<List<LocalTime>> consultarDisponibilidad(
            @RequestParam Long professionalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam Long servicioId
    ) {
        return ResponseEntity.ok(
                bookingService.consultarDisponibilidad(professionalId, fecha, servicioId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<BookingResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelar(id));
    }
}

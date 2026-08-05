package com.encodev.reservaswavu.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByBusinessId(Long businessId);

    @Query("""
        SELECT b FROM Booking b
        WHERE b.professional.id = :professionalId
        AND b.estado <> :estadoCancelada
        AND b.fechaHoraInicio < :finRango
        AND b.fechaHoraFin > :inicioRango
        """)
    List<Booking> findReservasActivasEnRango(
            @Param("professionalId") Long professionalId,
            @Param("estadoCancelada") EstadoReserva estadoCancelada,
            @Param("inicioRango") LocalDateTime inicioRango,
            @Param("finRango") LocalDateTime finRango
    );
}

package com.encodev.reservaswavu.horario;

import com.encodev.reservaswavu.professional.Professional;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "schedule_exception")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleException {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professional_id", nullable = false)
    private Professional professional;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private Boolean disponible;

    @Column(name = "hora_inicio_custom")
    private LocalTime horaInicioCustom;

    @Column(name = "hora_fin_custom")
    private LocalTime horaFinCustom;
}

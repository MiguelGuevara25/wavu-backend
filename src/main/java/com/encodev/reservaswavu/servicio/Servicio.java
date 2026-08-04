package com.encodev.reservaswavu.servicio;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.professional.Professional;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "service")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    @Column(nullable = false)
    private BigDecimal precio;

    @Column(nullable = false)
    private Boolean activo;

    @ManyToMany
    @JoinTable(
            name = "professional_service",
            joinColumns = @JoinColumn(name = "service_id"),
            inverseJoinColumns = @JoinColumn(name = "professional_id")
    )
    @Builder.Default
    private Set<Professional> profesionales = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        if (activo == null) activo = true;
    }
}
package com.encodev.reservaswavu.horario;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScheduleExceptionRepository extends JpaRepository<ScheduleException, Long> {
    List<ScheduleException> findByProfessionalId(Long professionalId);
    Optional<ScheduleException> findByProfessionalIdAndFecha(Long professionalId, LocalDate fecha);
}
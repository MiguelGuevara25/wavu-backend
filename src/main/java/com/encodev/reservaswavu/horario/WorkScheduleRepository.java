package com.encodev.reservaswavu.horario;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, Long> {
    List<WorkSchedule> findByProfessionalId(Long professionalId);
}

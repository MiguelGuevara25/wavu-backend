package com.encodev.reservaswavu.booking;

import com.encodev.reservaswavu.horario.ScheduleException;
import com.encodev.reservaswavu.horario.ScheduleExceptionRepository;
import com.encodev.reservaswavu.horario.WorkSchedule;
import com.encodev.reservaswavu.horario.WorkScheduleRepository;
import com.encodev.reservaswavu.horario.DiaSemana;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final WorkScheduleRepository workScheduleRepository;
    private final ScheduleExceptionRepository scheduleExceptionRepository;
    private final BookingRepository bookingRepository;

    /**
     * Devuelve la lista de horas de inicio disponibles para un profesional,
     * en una fecha dada, para un servicio de cierta duración.
     */
    public List<LocalTime> calcularHorariosDisponibles(
            Long professionalId, LocalDate fecha, Integer duracionMinutos) {

        // 1. Revisar si hay una excepción para esa fecha exacta
        Optional<ScheduleException> excepcion = scheduleExceptionRepository
                .findByProfessionalIdAndFecha(professionalId, fecha);

        LocalTime horaInicioJornada;
        LocalTime horaFinJornada;

        if (excepcion.isPresent()) {
            ScheduleException exc = excepcion.get();
            if (!Boolean.TRUE.equals(exc.getDisponible())) {
                // Día libre completo: no hay ningún horario disponible
                return List.of();
            }
            // Horario custom de la excepción, sobrescribe el horario normal
            horaInicioJornada = exc.getHoraInicioCustom();
            horaFinJornada = exc.getHoraFinCustom();
        } else {
            // 2. Sin excepción: usar el horario normal de ese día de la semana
            DiaSemana diaSemana = convertirADiaSemana(fecha.getDayOfWeek());
            List<WorkSchedule> horarios = workScheduleRepository.findByProfessionalId(professionalId);

            Optional<WorkSchedule> horarioDelDia = horarios.stream()
                    .filter(h -> h.getDiaSemana() == diaSemana)
                    .findFirst();

            if (horarioDelDia.isEmpty()) {
                // El profesional no trabaja ese día de la semana
                return List.of();
            }

            horaInicioJornada = horarioDelDia.get().getHoraInicio();
            horaFinJornada = horarioDelDia.get().getHoraFin();
        }

        // 3. Traer las reservas activas de ese profesional en ese día completo
        LocalDateTime inicioDelDia = fecha.atStartOfDay();
        LocalDateTime finDelDia = fecha.atTime(LocalTime.MAX);
        List<Booking> reservasActivas = bookingRepository
                .findReservasActivasEnRango(professionalId, EstadoReserva.CANCELADA, inicioDelDia, finDelDia);

        // 4. Generar slots según la duración del servicio, y descartar los que
        //    se solapen con alguna reserva existente
        List<LocalTime> slotsDisponibles = new ArrayList<>();
        LocalTime cursor = horaInicioJornada;

        while (true) {
            LocalTime finSlot = cursor.plusMinutes(duracionMinutos);
            if (finSlot.isAfter(horaFinJornada)) {
                break; // ya no cabe otro servicio completo dentro de la jornada
            }

            LocalDateTime inicioSlotDateTime = fecha.atTime(cursor);
            LocalDateTime finSlotDateTime = fecha.atTime(finSlot);

            boolean seSolapaConAlgunaReserva = reservasActivas.stream().anyMatch(reserva ->
                    inicioSlotDateTime.isBefore(reserva.getFechaHoraFin())
                            && finSlotDateTime.isAfter(reserva.getFechaHoraInicio())
            );

            if (!seSolapaConAlgunaReserva) {
                slotsDisponibles.add(cursor);
            }

            cursor = cursor.plusMinutes(30); // incrementos de 30 min entre slots posibles
        }

        return slotsDisponibles;
    }

    private DiaSemana convertirADiaSemana(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> DiaSemana.LUN;
            case TUESDAY -> DiaSemana.MAR;
            case WEDNESDAY -> DiaSemana.MIE;
            case THURSDAY -> DiaSemana.JUE;
            case FRIDAY -> DiaSemana.VIE;
            case SATURDAY -> DiaSemana.SAB;
            case SUNDAY -> DiaSemana.DOM;
        };
    }
}

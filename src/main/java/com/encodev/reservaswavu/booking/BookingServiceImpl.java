package com.encodev.reservaswavu.booking;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.business.BusinessRepository;
import com.encodev.reservaswavu.client.Client;
import com.encodev.reservaswavu.client.ClientRepository;
import com.encodev.reservaswavu.professional.Professional;
import com.encodev.reservaswavu.professional.ProfessionalRepository;
import com.encodev.reservaswavu.servicio.Servicio;
import com.encodev.reservaswavu.servicio.ServicioRepository;
import com.encodev.reservaswavu.booking.dto.BookingRequest;
import com.encodev.reservaswavu.booking.dto.BookingResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.shared.security.UsuarioActualProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BusinessRepository businessRepository;
    private final ServicioRepository servicioRepository;
    private final ProfessionalRepository professionalRepository;
    private final ClientRepository clientRepository;
    private final AvailabilityService availabilityService;
    private final BookingMapper bookingMapper;
    private final UsuarioActualProvider usuarioActualProvider;

    @Override
    public BookingResponse crear(BookingRequest request) {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Negocio no encontrado con id: " + businessId));

        Servicio servicio = obtenerYValidarPertenencia(
                servicioRepository.findById(request.servicioId()), businessId,
                s -> s.getBusiness().getId(), "Servicio no encontrado con id: " + request.servicioId());

        Professional professional = obtenerYValidarPertenencia(
                professionalRepository.findById(request.professionalId()), businessId,
                p -> p.getBusiness().getId(), "Profesional no encontrado con id: " + request.professionalId());

        Client client = obtenerYValidarPertenencia(
                clientRepository.findById(request.clientId()), businessId,
                c -> c.getBusiness().getId(), "Cliente no encontrado con id: " + request.clientId());

        // Primera capa de protección: verificamos disponibilidad en la aplicación,
        // ANTES de intentar guardar, para poder dar un mensaje de error claro.
        LocalDate fecha = request.fechaHoraInicio().toLocalDate();
        LocalTime horaSolicitada = request.fechaHoraInicio().toLocalTime();

        List<LocalTime> disponibles = availabilityService.calcularHorariosDisponibles(
                professional.getId(), fecha, servicio.getDuracionMinutos());

        if (!disponibles.contains(horaSolicitada)) {
            throw new IllegalArgumentException(
                    "El horario solicitado no está disponible para este profesional");
        }

        Booking booking = bookingMapper.toEntity(request, business, servicio, professional, client);

        try {
            // Segunda capa de protección: el EXCLUDE constraint de Postgres.
            // Es nuestra red de seguridad final ante condiciones de carrera
            // (dos personas reservando el mismo slot casi al mismo tiempo).
            Booking guardado = bookingRepository.save(booking);
            return bookingMapper.toResponse(guardado);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "El horario solicitado acaba de ser reservado por otra persona. Intenta con otro horario.");
        }
    }

    @Override
    public List<BookingResponse> listarDeMiNegocio() {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();
        return bookingRepository.findByBusinessId(businessId).stream()
                .map(bookingMapper::toResponse)
                .toList();
    }

    @Override
    public List<LocalTime> consultarDisponibilidad(Long professionalId, LocalDate fecha, Long servicioId) {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();

        Servicio servicio = obtenerYValidarPertenencia(
                servicioRepository.findById(servicioId), businessId,
                s -> s.getBusiness().getId(), "Servicio no encontrado con id: " + servicioId);

        obtenerYValidarPertenencia(
                professionalRepository.findById(professionalId), businessId,
                p -> p.getBusiness().getId(), "Profesional no encontrado con id: " + professionalId);

        return availabilityService.calcularHorariosDisponibles(
                professionalId, fecha, servicio.getDuracionMinutos());
    }

    @Override
    public BookingResponse cancelar(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id: " + id));

        Long businessIdActual = usuarioActualProvider.obtenerBusinessIdActual();
        if (!booking.getBusiness().getId().equals(businessIdActual)) {
            throw new ResourceNotFoundException("Reserva no encontrada con id: " + id);
        }

        booking.setEstado(EstadoReserva.CANCELADA);
        Booking guardado = bookingRepository.save(booking);
        return bookingMapper.toResponse(guardado);
    }

    // Método de ayuda: busca una entidad por id y valida que pertenezca al
    // negocio actual, para no repetir el mismo patrón 3 veces en "crear()".
    private <T> T obtenerYValidarPertenencia(
            java.util.Optional<T> entidadOpt, Long businessIdActual,
            java.util.function.Function<T, Long> extractorBusinessId, String mensajeError) {

        T entidad = entidadOpt.orElseThrow(() -> new ResourceNotFoundException(mensajeError));
        if (!extractorBusinessId.apply(entidad).equals(businessIdActual)) {
            throw new ResourceNotFoundException(mensajeError);
        }
        return entidad;
    }
}

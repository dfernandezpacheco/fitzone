package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.dto.request.CrearTurnoRecepcionDto;
import es.safareyes.fitzone.dto.response.MonitorRecepcionDto;
import es.safareyes.fitzone.dto.response.ReservaListadoRecepcionDto;
import es.safareyes.fitzone.dto.response.ReservaRecepcionDto;
import es.safareyes.fitzone.dto.response.TurnoRecepcionDto;
import es.safareyes.fitzone.exception.RecursoNoEncontradoException;
import es.safareyes.fitzone.exception.ReglaNegocioException;
import es.safareyes.fitzone.modelos.Actividad;
import es.safareyes.fitzone.modelos.Monitor;
import es.safareyes.fitzone.modelos.Reserva;
import es.safareyes.fitzone.modelos.Socio;
import es.safareyes.fitzone.repositorios.IActividadRepository;
import es.safareyes.fitzone.repositorios.IMonitorRepository;
import es.safareyes.fitzone.repositorios.IReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecepcionTurnosService {

    private final IActividadRepository actividadRepository;
    private final IMonitorRepository monitorRepository;
    private final IReservaRepository reservaRepository;

    @Transactional(readOnly = true)
    public List<TurnoRecepcionDto> listarTurnos(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
        return actividadRepository.listarTurnosPorFecha(inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<MonitorRecepcionDto> listarMonitores() {
        return monitorRepository.findAllByOrderByNombreAscApellidoAsc().stream()
                .map(m -> new MonitorRecepcionDto(m.getId(), m.getNombre(), m.getApellido(), m.getTelefono()))
                .toList();
    }

    @Transactional
    public TurnoRecepcionDto crearTurno(CrearTurnoRecepcionDto dto) {
        if (dto.fecha().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No puedes programar una actividad en una fecha pasada.");
        }
        if (dto.duracion().equals(LocalTime.MIDNIGHT) || dto.duracion().isBefore(LocalTime.of(0, 15))) {
            throw new ReglaNegocioException("La duración debe ser de al menos 15 minutos.");
        }

        int inicioNuevo = dto.hora().toSecondOfDay();
        int finNuevo = inicioNuevo + dto.duracion().toSecondOfDay();
        if (finNuevo > 24 * 60 * 60) {
            throw new ReglaNegocioException("La actividad debe finalizar antes de medianoche.");
        }

        Monitor monitor = monitorRepository.findById(dto.monitorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado el monitor seleccionado."));

        String sala = dto.sala().trim();
        LocalDateTime inicioDia = dto.fecha().atStartOfDay();
        LocalDateTime finDia = dto.fecha().plusDays(1).atStartOfDay();
        List<Actividad> actividadesDelDia = actividadRepository.findByDiaGreaterThanEqualAndDiaLessThan(inicioDia, finDia);

        for (Actividad existente : actividadesDelDia) {
            int inicioExistente = existente.getDia().toLocalTime().toSecondOfDay();
            int finExistente = inicioExistente + existente.getDuracion().toSecondOfDay();

            if (inicioNuevo < finExistente && finNuevo > inicioExistente) {
                if (existente.getSala() != null && existente.getSala().equalsIgnoreCase(sala)) {
                    throw new ReglaNegocioException("La sala ya está ocupada durante ese horario.");
                }
                if (existente.getMonitor() != null && existente.getMonitor().getId().equals(monitor.getId())) {
                    throw new ReglaNegocioException("El monitor ya tiene otra actividad durante ese horario.");
                }
            }
        }

        Actividad actividad = new Actividad();
        actividad.setNombre(dto.nombre().trim());
        actividad.setDia(dto.fecha().atTime(dto.hora()));
        actividad.setHora(dto.hora());
        actividad.setDuracion(dto.duracion());
        actividad.setSala(sala);
        actividad.setAforoMaximo(dto.aforoMaximo());
        actividad.setMonitor(monitor);

        Actividad guardada = actividadRepository.save(actividad);

        return new TurnoRecepcionDto(
                guardada.getId(),
                guardada.getNombre(),
                guardada.getDia(),
                guardada.getHora(),
                guardada.getDuracion(),
                guardada.getSala(),
                guardada.getAforoMaximo(),
                monitor.getId(),
                monitor.getNombre() + " " + monitor.getApellido(),
                0L
        );
    }

    @Transactional(readOnly = true)
    public List<ReservaListadoRecepcionDto> listarReservas(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new ReglaNegocioException("La fecha final no puede ser anterior a la inicial.");
        }
        return reservaRepository.listarReservasPorRango(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public List<ReservaRecepcionDto> listarReservasActividad(Integer actividadId) {
        if (!actividadRepository.existsById(actividadId)) {
            throw new RecursoNoEncontradoException("No se ha encontrado la actividad.");
        }

        return reservaRepository.findByActividad_IdAndEstadoTrueOrderByFechaReservaAsc(actividadId).stream()
                .map(reserva -> {
                    Socio socio = reserva.getSocio();
                    return new ReservaRecepcionDto(
                            reserva.getId(),
                            socio.getId(),
                            socio.getNombre(),
                            socio.getApellidos(),
                            reserva.getFechaReserva(),
                            reserva.getEstado(),
                            reserva.getAsistio()
                    );
                })
                .toList();
    }

    @Transactional
    public void actualizarAsistencia(Integer actividadId, Integer reservaId, Boolean asistio) {
        Reserva reserva = reservaRepository.findByIdAndActividad_Id(reservaId, actividadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado la reserva de esta actividad."));

        if (!Boolean.TRUE.equals(reserva.getEstado())) {
            throw new ReglaNegocioException("No se puede registrar asistencia para una reserva cancelada.");
        }

        reserva.setAsistio(asistio);
        reservaRepository.save(reserva);
    }

    @Transactional
    public void cancelarReserva(Integer actividadId, Integer reservaId) {
        Reserva reserva = reservaRepository.findByIdAndActividad_Id(reservaId, actividadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado la reserva para esta actividad."));

        if (!Boolean.TRUE.equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya está cancelada.");
        }

        reserva.setEstado(false);
        reservaRepository.save(reserva);
    }
}
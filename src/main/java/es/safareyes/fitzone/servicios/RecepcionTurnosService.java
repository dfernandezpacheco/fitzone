package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.conversores.ActividadMapper;
import es.safareyes.fitzone.conversores.MonitorMapper;
import es.safareyes.fitzone.conversores.ReservaMapper;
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
    private final ActividadMapper actividadMapper;
    private final MonitorMapper monitorMapper;
    private final ReservaMapper reservaMapper;

    @Transactional(readOnly = true)
    public List<TurnoRecepcionDto> listarTurnos(LocalDate fecha) {
        return actividadRepository.listarTurnosPorFecha(fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public List<MonitorRecepcionDto> listarMonitores() {
        return monitorMapper.toDtoList(monitorRepository.findAllByOrderByNombreAscApellidoAsc());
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
        List<Actividad> actividadesDelDia = actividadRepository.findByDiaGreaterThanEqualAndDiaLessThan(
                dto.fecha().atStartOfDay(), dto.fecha().plusDays(1).atStartOfDay());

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

        Actividad guardada = actividadRepository.save(actividadMapper.toEntity(dto, monitor));
        return actividadMapper.toTurnoRecepcionDto(guardada, 0L);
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
        return reservaMapper.toRecepcionDtoList(
                reservaRepository.findByActividad_IdAndEstadoTrueOrderByFechaReservaAsc(actividadId)
        );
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
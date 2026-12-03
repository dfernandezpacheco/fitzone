package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.conversores.ActividadMapper;
import es.safareyes.fitzone.conversores.ReservaMapper;
import es.safareyes.fitzone.conversores.SocioMapper;
import es.safareyes.fitzone.dto.request.ActualizarSocioDto;
import es.safareyes.fitzone.dto.request.CrearSocioDto;
import es.safareyes.fitzone.dto.response.*;
import es.safareyes.fitzone.exception.RecursoNoEncontradoException;
import es.safareyes.fitzone.exception.ReglaNegocioException;
import es.safareyes.fitzone.modelos.*;
import es.safareyes.fitzone.repositorios.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocioService {

    private final ISocioRepository socioRepository;
    private final IPlanRepository planRepository;
    private final IReservaRepository reservaRepository;
    private final ICuotaRepository cuotaRepository;
    private final IActividadRepository actividadRepository;
    private final SocioMapper socioMapper;
    private final ReservaMapper reservaMapper;
    private final ActividadMapper actividadMapper;

    @Transactional
    public SocioResponseDto crearSocio(CrearSocioDto dto) {
        String dni = dto.dni().trim().toUpperCase();
        String email = dto.email().trim().toLowerCase();

        if (socioRepository.existsByDni(dni)) {
            throw new ReglaNegocioException("Ya existe un socio registrado con el DNI: " + dni);
        }
        if (socioRepository.existsByEmailIgnoreCase(email)) {
            throw new ReglaNegocioException("Ya existe un socio registrado con el Email: " + email);
        }

        Plan plan = planRepository.findById(dto.planId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado con ID: " + dto.planId()));

        Socio socio = socioMapper.toEntity(dto, plan);
        return socioMapper.toDto(socioRepository.save(socio));
    }

    @Transactional(readOnly = true)
    public Page<SocioResponseDto> obtenerTodosPaginados(Pageable pageable) {
        return socioRepository.findAll(pageable).map(socioMapper::toDto);
    }

    @Transactional(readOnly = true)
    public SocioResponseDto obtenerPorId(Integer id) {
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio no encontrado con ID: " + id));
        return socioMapper.toDto(socio);
    }

    @Transactional
    public SocioResponseDto actualizarSocio(Integer id, ActualizarSocioDto dto) {
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio no encontrado con ID: " + id));

        String email = dto.email().trim().toLowerCase();
        if (socioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ReglaNegocioException("Ya existe otro socio registrado con el email: " + email);
        }

        Plan plan = planRepository.findById(dto.planId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado con ID: " + dto.planId()));

        socioMapper.updateEntity(dto, plan, socio);

        if (socio.getUsuario() != null) {
            socio.getUsuario().setUsuario(email);
        }

        return socioMapper.toDto(socioRepository.save(socio));
    }

    @Transactional
    public SocioResponseDto cambiarEstado(Integer id, Boolean activo) {
        Socio socio = socioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio no encontrado con ID: " + id));
        socio.setActivo(activo);
        return socioMapper.toDto(socioRepository.save(socio));
    }

    @Transactional(readOnly = true)
    public MiPerfilSocioDto obtenerMiPerfil(String nombreUsuario) {
        return socioMapper.toMiPerfilDto(buscarSocioPorUsuario(nombreUsuario));
    }

    @Transactional(readOnly = true)
    public ResumenSocioDto obtenerResumen(String nombreUsuario) {
        Socio socio = buscarSocioPorUsuario(nombreUsuario);
        LocalDateTime ahora = LocalDateTime.now();
        YearMonth mesActual = YearMonth.now();

        List<Reserva> reservasActivas = reservaRepository.findReservasBySocioId(socio.getId()).stream()
                .filter(r -> Boolean.TRUE.equals(r.getEstado()))
                .filter(r -> r.getActividad() != null && r.getActividad().getDia() != null)
                .toList();

        List<Reserva> futuras = reservasActivas.stream()
                .filter(r -> !r.getActividad().getDia().isBefore(ahora))
                .sorted(Comparator.comparing(r -> r.getActividad().getDia()))
                .toList();

        int clasesEsteMes = (int) reservasActivas.stream()
                .filter(r -> YearMonth.from(r.getActividad().getDia()).equals(mesActual))
                .count();

        List<ActividadResumenDto> recientes = reservasActivas.stream()
                .filter(r -> r.getActividad().getDia().isBefore(ahora))
                .sorted(Comparator.comparing((Reserva r) -> r.getActividad().getDia()).reversed())
                .limit(3)
                .map(reservaMapper::toActividadResumenDto)
                .toList();

        Optional<Cuota> cuota = cuotaRepository.findFirstBySocioIdAndMesAndAnioOrderByIdDesc(
                socio.getId(), mesActual.getMonthValue(), mesActual.getYear());

        String estadoCuota = cuota
                .map(c -> esCuotaPagada(c.getEstado()) ? "Al día" : "Pendiente")
                .orElse("Sin cuota generada");

        return new ResumenSocioDto(
                clasesEsteMes,
                futuras.size(),
                estadoCuota,
                futuras.isEmpty() ? null : reservaMapper.toActividadResumenDto(futuras.get(0)),
                recientes
        );
    }

    @Transactional(readOnly = true)
    public List<ReservaSocioDto> obtenerMisReservas(String nombreUsuario) {
        Socio socio = buscarSocioPorUsuario(nombreUsuario);
        return reservaMapper.toSocioDtoList(reservaRepository.findReservasBySocioId(socio.getId()));
    }

    @Transactional
    public ReservaSocioDto reservarActividad(String nombreUsuario, Integer actividadId) {
        Socio socio = buscarSocioPorUsuario(nombreUsuario);
        if (!Boolean.TRUE.equals(socio.getActivo())) {
            throw new ReglaNegocioException("Tu cuenta de socio no está activa.");
        }
        Actividad actividad = actividadRepository.findById(actividadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado la actividad."));

        if (actividad.getDia() == null || !actividad.getDia().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("No puedes reservar una actividad que ya ha comenzado.");
        }
        if (reservaRepository.existsBySocio_IdAndActividad_IdAndEstadoTrue(socio.getId(), actividadId)) {
            throw new ReglaNegocioException("Ya tienes una reserva activa para esta actividad.");
        }
        long reservasConfirmadas = reservaRepository.countByActividad_IdAndEstadoTrue(actividadId);
        if (reservasConfirmadas >= actividad.getAforoMaximo()) {
            throw new ReglaNegocioException("No quedan plazas disponibles para esta actividad.");
        }
        Reserva reserva = new Reserva();
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setEstado(true);
        reserva.setSocio(socio);
        reserva.setActividad(actividad);

        return reservaMapper.toSocioDto(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ActividadDisponibleSocioDto> obtenerActividadesDisponibles() {
        return actividadRepository.findByDiaAfterOrderByDiaAsc(LocalDateTime.now()).stream()
                .map(actividad -> actividadMapper.toDisponibleSocioDto(
                        actividad,
                        reservaRepository.countByActividad_IdAndEstadoTrue(actividad.getId())
                ))
                .filter(a -> a.plazasDisponibles() > 0)
                .toList();
    }

    @Transactional
    public void cancelarReserva(String nombreUsuario, Integer reservaId) {
        Socio socio = buscarSocioPorUsuario(nombreUsuario);

        Reserva reserva = reservaRepository.findByIdAndSocio_Id(reservaId, socio.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado esa reserva."));

        if (!Boolean.TRUE.equals(reserva.getEstado())) {
            throw new ReglaNegocioException("Esta reserva ya está cancelada.");
        }

        if (reserva.getActividad().getDia() == null || !reserva.getActividad().getDia().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("No puedes cancelar una actividad que ya ha comenzado.");
        }

        reserva.setEstado(false);
        reservaRepository.save(reserva);
    }

    private Socio buscarSocioPorUsuario(String nombreUsuario) {
        return socioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un socio asociado a este usuario."));
    }

    private boolean esCuotaPagada(String estado) {
        return "PAGADA".equalsIgnoreCase(estado) || "PAGADO".equalsIgnoreCase(estado);
    }
}
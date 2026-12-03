package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.conversores.CuotaMapper;
import es.safareyes.fitzone.dto.response.CuotaAdminDto;
import es.safareyes.fitzone.dto.response.GeneracionCuotasResponseDto;
import es.safareyes.fitzone.exception.RecursoNoEncontradoException;
import es.safareyes.fitzone.exception.ReglaNegocioException;
import es.safareyes.fitzone.modelos.Cuota;
import es.safareyes.fitzone.modelos.Socio;
import es.safareyes.fitzone.repositorios.ICuotaRepository;
import es.safareyes.fitzone.repositorios.ISocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuotaAdminService {

    private final ICuotaRepository cuotaRepository;
    private final ISocioRepository socioRepository;
    private final CuotaMapper cuotaMapper;

    @Transactional(readOnly = true)
    public Page<CuotaAdminDto> listarCuotas(Pageable pageable) {
        return cuotaRepository.listarCuotasAdmin(pageable);
    }
    // Endpoint 7: Generación mensual de cuotas
    @Transactional
    public GeneracionCuotasResponseDto generarCuotasMensuales(Integer mes, Integer anio) {
        if (mes == null || mes < 1 || mes > 12) {
            throw new ReglaNegocioException("El mes debe estar comprendido entre 1 y 12.");
        }
        if (anio == null || anio < 2000 || anio > 2100) {
            throw new ReglaNegocioException("El año indicado no es válido.");
        }

        int desactivados = socioRepository.desactivarSociosMorosos();
        List<Socio> activos = socioRepository.findByActivoTrue();
        int generadas = 0;

        for (Socio socio : activos) {
            if (socio.getPlan() != null && !cuotaRepository.existsBySocioIdAndMesAndAnio(socio.getId(), mes, anio)) {
                Cuota nueva = new Cuota();
                nueva.setSocio(socio);
                nueva.setMes(mes);
                nueva.setAnio(anio);
                Double precio = socio.getPlan().getPrecioMesual();
                nueva.setImporte(precio != null ? BigDecimal.valueOf(precio) : BigDecimal.ZERO);
                nueva.setEstado("PENDIENTE");
                cuotaRepository.save(nueva);
                generadas++;
            }
        }
        return new GeneracionCuotasResponseDto(mes, anio, generadas, desactivados);
    }
    // Endpoint 9: Historial paginado de cuotas de un socio
    @Transactional(readOnly = true)
    public Page<CuotaAdminDto> listarCuotasPorSocio(Integer socioId, Pageable pageable) {
        if (!socioRepository.existsById(socioId)) {
            throw new RecursoNoEncontradoException("No existe el socio con id " + socioId);
        }
        return cuotaRepository.findBySocioIdOrderByAnioDescMesDesc(socioId, pageable)
                .map(cuotaMapper::toDto);
    }
    // Endpoint 10: Socios morosos de un mes
    @Transactional(readOnly = true)
    public List<CuotaAdminDto> listarPendientes(Integer mes, Integer anio) {
        return cuotaMapper.toDtoList(cuotaRepository.findPendientesByMesAndAnio(mes, anio));
    }
}
package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.conversores.CuotaMapper;
import es.safareyes.fitzone.dto.response.CuotaAdminDto;
import es.safareyes.fitzone.dto.response.ResumenCuotasRecepcionDto;
import es.safareyes.fitzone.exception.RecursoNoEncontradoException;
import es.safareyes.fitzone.exception.ReglaNegocioException;
import es.safareyes.fitzone.modelos.Cuota;
import es.safareyes.fitzone.repositorios.ICuotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RecepcionCuotaService {

    private final ICuotaRepository cuotaRepository;
    private final CuotaMapper cuotaMapper;

    @Transactional(readOnly = true)
    public Page<CuotaAdminDto> listarCuotas(Pageable pageable) {
        return cuotaRepository.listarCuotasAdmin(pageable);
    }

    @Transactional(readOnly = true)
    public ResumenCuotasRecepcionDto obtenerResumen() {
        return new ResumenCuotasRecepcionDto(
                cuotaRepository.count(),
                cuotaRepository.countByEstadoIgnoreCase("PAGADO"),
                cuotaRepository.countByEstadoIgnoreCase("PENDIENTE"),
                cuotaRepository.countByEstadoIgnoreCase("CANCELADO")
        );
    }

    @Transactional
    public CuotaAdminDto registrarPago(Integer id) {
        Cuota cuota = cuotaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado la cuota."));

        String estado = cuota.getEstado().trim().toUpperCase();
        if ("PAGADO".equals(estado)) {
            throw new ReglaNegocioException("Esta cuota ya está pagada.");
        }
        if ("CANCELADO".equals(estado)) {
            throw new ReglaNegocioException("No se puede cobrar una cuota cancelada.");
        }
        if (!"PENDIENTE".equals(estado)) {
            throw new ReglaNegocioException("El estado de la cuota no permite registrar el cobro.");
        }

        cuota.setEstado("PAGADO");
        cuota.setFechaPago(LocalDateTime.now());
        return cuotaMapper.toDto(cuotaRepository.save(cuota));
    }
}
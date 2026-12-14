package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.dto.integracion.EstadoSocioResponse;
import es.safareyes.fitzone.modelos.Socio;
import es.safareyes.fitzone.exception.RecursoNoEncontradoException; // Usa el import de tu excepción 404
import es.safareyes.fitzone.repositorios.ICuotaRepository;
import es.safareyes.fitzone.repositorios.ISocioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocioIntegracionService {

    private static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE";

    private final ISocioRepository socioRepository;
    private final ICuotaRepository cuotaRepository;

    @Transactional(readOnly = true)
    public EstadoSocioResponse consultarEstado(String dni) {
        if (!esDniValido(dni)) {
            throw new IllegalArgumentException("El DNI no tiene un formato o letra válidos: " + dni);
        }
        String dniNormalizado = dni.trim().toUpperCase();
        Socio socio = socioRepository.findByDniIgnoreCase(dniNormalizado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún socio con DNI " + dniNormalizado));
        LocalDate hoy = LocalDate.now();
        long cuotasVencidas = cuotaRepository.contarCuotasVencidasPendientes(
                socio.getId(),
                hoy.getYear(),
                hoy.getMonthValue()
        );
        boolean activo = Boolean.TRUE.equals(socio.getActivo());
        boolean alCorriente = cuotasVencidas == 0;
        String nombrePlan = socio.getPlan() != null ? socio.getPlan().getNombre() : "SIN_PLAN";

        log.info("Integración consulta estado DNI {}: activo={}, alCorriente={}",
                dniNormalizado, activo, alCorriente);
        return new EstadoSocioResponse(dniNormalizado, activo, alCorriente, nombrePlan);
    }
    private boolean esDniValido(String dni) {
        if (dni == null) {
            return false;
        }
        String limpio = dni.trim().toUpperCase();
        if (!limpio.matches("^[0-9]{8}[A-Z]$")) {
            return false;
        }
        int numero = Integer.parseInt(limpio.substring(0, 8));
        char letra = limpio.charAt(8);
        return LETRAS_DNI.charAt(numero % 23) == letra;
    }
}
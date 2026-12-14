package es.safareyes.fitzone.servicios;

import es.safareyes.fitzone.client.IntegracionNoDisponibleException;
import es.safareyes.fitzone.client.IntegracionRechazadaException;
import es.safareyes.fitzone.client.ParkControlClient;
import es.safareyes.fitzone.client.dto.BonificacionResponse;
import es.safareyes.fitzone.client.dto.CrearBonificacionRequest;
import es.safareyes.fitzone.dto.response.ResultadoIntegracion;
import es.safareyes.fitzone.modelos.Socio;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BonificacionParkingService {

    private static final String SERVICIO = "PARKCONTROL";

    private final ParkControlClient parkControlClient;

    public ResultadoIntegracion bonificar(Socio socio, Number accesoId) {
        if (socio == null || socio.getMatricula() == null || socio.getMatricula().isBlank()) {
            return ResultadoIntegracion.noAplica(SERVICIO, "El socio no tiene matrícula registrada");
        }

        String matricula = socio.getMatricula().trim().toUpperCase();
        String referencia = "ACC-" + accesoId;

        try {
            CrearBonificacionRequest peticion = new CrearBonificacionRequest(matricula, "FITZONE", referencia);
            BonificacionResponse respuesta = parkControlClient.aplicar(peticion);

            log.info("Bonificación aplicada para matrícula {}: {} minutos", matricula, respuesta.minutosAplicados());
            return ResultadoIntegracion.ok(
                    SERVICIO,
                    "Bonificación de " + respuesta.minutosAplicados() + " minutos aplicada",
                    true
            );
        } catch (IntegracionRechazadaException e) {
            log.warn("Bonificación rechazada para matrícula {}: {}", matricula, e.getMessage());
            return ResultadoIntegracion.rechazado(SERVICIO, "No tiene ticket activo o la bonificación ya fue aplicada");
        } catch (IntegracionNoDisponibleException | FeignException e) {
            log.error("ParkControl no disponible para matrícula {}: {}", matricula, e.getMessage());
            return ResultadoIntegracion.noDisponible(SERVICIO, "Servicio de parking no disponible");
        }
    }
}
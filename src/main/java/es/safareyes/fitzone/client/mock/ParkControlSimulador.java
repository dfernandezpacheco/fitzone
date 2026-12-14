package es.safareyes.fitzone.client.mock;

import es.safareyes.fitzone.client.dto.BonificacionResponse;
import es.safareyes.fitzone.client.dto.CrearBonificacionRequest;
import es.safareyes.fitzone.exception.RecursoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/integracion")
@Profile("mock")
@Slf4j
public class ParkControlSimulador {

    @PostMapping("/bonificaciones")
    public BonificacionResponse aplicar(@RequestBody CrearBonificacionRequest peticion) throws InterruptedException {
        String m = peticion.matricula();
        log.info("SIMULADOR ParkControl: bonificación para {}", m);
        if (m.startsWith("9")) {
            Thread.sleep(5000);
        }
        if (m.startsWith("0")) {
            throw new RecursoNoEncontradoException("Sin ticket activo");
        }
        if (m.startsWith("5")) {
            throw new IllegalStateException("Fallo simulado");
        }
        return new BonificacionResponse(m, 842L, "GIMNASIO", 60, new BigDecimal("1.35"));
    }
}
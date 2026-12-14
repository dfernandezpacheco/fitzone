package es.safareyes.fitzone.client;

import es.safareyes.fitzone.client.dto.BonificacionResponse;
import es.safareyes.fitzone.client.dto.CrearBonificacionRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "parkcontrol",
        url = "${safareyes.parkcontrol.url}",
        configuration = ClienteIntegracionConfig.class
)
public interface ParkControlClient {
    @PostMapping("/api/v1/integracion/bonificaciones")
    BonificacionResponse aplicar(@RequestBody CrearBonificacionRequest peticion);
}
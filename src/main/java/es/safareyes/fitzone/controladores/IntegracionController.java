package es.safareyes.fitzone.controladores;

import es.safareyes.fitzone.dto.integracion.EstadoSocioResponse;
import es.safareyes.fitzone.servicios.SocioIntegracionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/integracion")
@RequiredArgsConstructor
public class IntegracionController {

    private final SocioIntegracionService socioIntegracionService;

    @GetMapping("/socios/{dni}/estado")
    public EstadoSocioResponse estado(@PathVariable("dni") String dni) {
        return socioIntegracionService.consultarEstado(dni);
    }
}
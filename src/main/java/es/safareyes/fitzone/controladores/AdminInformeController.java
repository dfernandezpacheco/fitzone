package es.safareyes.fitzone.controladores;

import es.safareyes.fitzone.dto.response.InformeAdminDto;
import es.safareyes.fitzone.servicios.InformeAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Year;

@RestController
@RequestMapping("/admin/informes")
@RequiredArgsConstructor
public class AdminInformeController {

    private final InformeAdminService informeAdminService;

    // Endpoint 16: GET /informes/ingresos?anio=
    @GetMapping({"", "/ingresos"})
    public ResponseEntity<InformeAdminDto> obtenerInforme(@RequestParam(required = false) Integer anio) {
        int anioSolicitado = (anio != null) ? anio : Year.now().getValue();
        return ResponseEntity.ok(informeAdminService.generarInforme(anioSolicitado));
    }
}
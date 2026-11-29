package es.safareyes.fitzone.controladores;

import es.safareyes.fitzone.dto.request.AccesoRequestDto;
import es.safareyes.fitzone.dto.response.AccesoResponseDto;
import es.safareyes.fitzone.dto.response.AforoResponseDto;
import es.safareyes.fitzone.servicios.AccesoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accesos")
@RequiredArgsConstructor
public class AccesoController {

    private final AccesoService accesoService;

    // Endpoint 11: POST /accesos/entrada
    @PostMapping("/entrada")
    public ResponseEntity<AccesoResponseDto> registrarEntrada(@Valid @RequestBody AccesoRequestDto dto) {
        return ResponseEntity.ok(accesoService.registrarEntrada(dto.dni()));
    }

    // Endpoint 12: POST /accesos/salida
    @PostMapping("/salida")
    public ResponseEntity<AccesoResponseDto> registrarSalida(@Valid @RequestBody AccesoRequestDto dto) {
        return ResponseEntity.ok(accesoService.registrarSalida(dto.dni()));
    }

    // Endpoint 13: GET /accesos/aforo
    @GetMapping("/aforo")
    public ResponseEntity<AforoResponseDto> consultarAforo() {
        return ResponseEntity.ok(accesoService.consultarAforo());
    }
}
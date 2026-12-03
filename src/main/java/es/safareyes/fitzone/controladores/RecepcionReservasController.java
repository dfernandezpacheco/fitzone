package es.safareyes.fitzone.controladores;

import es.safareyes.fitzone.dto.response.ReservaListadoRecepcionDto;
import es.safareyes.fitzone.servicios.RecepcionTurnosService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/recepcion/reservas")
@RequiredArgsConstructor
public class RecepcionReservasController {

    private final RecepcionTurnosService recepcionTurnosService;

    @GetMapping
    public ResponseEntity<List<ReservaListadoRecepcionDto>> listarReservas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(recepcionTurnosService.listarReservas(desde, hasta));
    }
}
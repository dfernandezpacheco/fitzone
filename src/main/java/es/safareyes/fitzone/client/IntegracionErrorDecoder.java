package es.safareyes.fitzone.client;

import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class IntegracionErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder porDefecto = new ErrorDecoder.Default();

    @Override
    public Exception decode(String metodo, Response respuesta) {
        int estado = respuesta.status();
        log.warn("Integración: {} respondió {}", metodo, estado);
        if (estado >= 400 && estado < 500) {
            return new IntegracionRechazadaException(
                    "La otra API rechazó la petición con un " + estado);
        }
        if (estado >= 500) {
            return new IntegracionNoDisponibleException(
                    "La otra API respondió con un " + estado);
        }
        return porDefecto.decode(metodo, respuesta);
    }
}
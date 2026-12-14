package es.safareyes.fitzone.client;

import es.safareyes.fitzone.configuracion.ApiKeyFilter;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class ClienteIntegracionConfig {

    @Bean
    RequestInterceptor apiKeyInterceptor(
            @Value("${safareyes.parkcontrol.api-key}") String clave) {
        return plantilla -> plantilla.header(ApiKeyFilter.CABECERA, clave);
    }

    @Bean
    ErrorDecoder integracionErrorDecoder() {
        return new IntegracionErrorDecoder();
    }
}
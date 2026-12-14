package es.safareyes.fitzone.configuracion;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {
    public static final String CABECERA = "X-API-KEY";
    private final String claveEsperada;
    public ApiKeyFilter(@Value("${safareyes.integracion.api-key}") String claveEsperada) {
        this.claveEsperada = claveEsperada;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion,
                                    HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        String recibida = peticion.getHeader(CABECERA);
        if (recibida != null && MessageDigest.isEqual(
                recibida.getBytes(StandardCharsets.UTF_8),
                claveEsperada.getBytes(StandardCharsets.UTF_8))) {
            var autenticacion = UsernamePasswordAuthenticationToken.authenticated(
                    "integracion",
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_INTEGRACION")));
            SecurityContext contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(autenticacion);
            SecurityContextHolder.setContext(contexto);
        } else {
            SecurityContextHolder.clearContext();
        }
        cadena.doFilter(peticion, respuesta);
    }
}
package es.safareyes.fitzone.dto.integracion;

public record EstadoSocioResponse(
        String dni,
        boolean socioActivo,
        boolean cuotaAlCorriente,
        String plan
) {}
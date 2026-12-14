package es.safareyes.fitzone.client.dto;

public record CrearBonificacionRequest(
        String matricula,
        String origen,
        String referencia
) {}
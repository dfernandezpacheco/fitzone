package es.safareyes.fitzone.client.dto;

import java.math.BigDecimal;

public record BonificacionResponse(
        String matricula,
        Long ticketId,
        String promocion,
        int minutosAplicados,
        BigDecimal importeActual
) {}
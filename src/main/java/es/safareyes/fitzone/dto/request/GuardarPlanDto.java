package es.safareyes.fitzone.dto.request;

import es.safareyes.fitzone.modelos.TipoPlan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GuardarPlanDto(
        @NotBlank(message = "El nombre del plan es obligatorio")
        String nombre,

        @NotNull(message = "El precio mensual es obligatorio")
        @Positive(message = "El precio mensual debe ser mayor que cero")
        Double precioMensual,

        @NotNull(message = "El tipo de plan es obligatorio")
        TipoPlan tipo
) {}
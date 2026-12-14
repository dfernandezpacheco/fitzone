package es.safareyes.fitzone.dto.response;

public record ResultadoIntegracion(
        String servicio,
        EstadoIntegracion estado,
        String detalle,
        boolean aplicado
) {
    public static ResultadoIntegracion ok(String s, String d, boolean aplicado) {
        return new ResultadoIntegracion(s, EstadoIntegracion.OK, d, aplicado);
    }

    public static ResultadoIntegracion noAplica(String s, String d) {
        return new ResultadoIntegracion(s, EstadoIntegracion.NO_APLICA, d, false);
    }

    public static ResultadoIntegracion rechazado(String s, String d) {
        return new ResultadoIntegracion(s, EstadoIntegracion.RECHAZADO, d, false);
    }

    public static ResultadoIntegracion noDisponible(String s, String d) {
        return new ResultadoIntegracion(s, EstadoIntegracion.NO_DISPONIBLE, d, false);
    }
}
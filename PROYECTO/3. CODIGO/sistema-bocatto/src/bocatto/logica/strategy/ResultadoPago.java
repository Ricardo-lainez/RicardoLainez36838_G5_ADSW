package bocatto.logica.strategy;

/** Respuesta de una estrategia de pago. */
public class ResultadoPago {
    private final boolean aprobado;
    private final String mensaje;
    private final double cambio;
    private final String detalle;

    private ResultadoPago(boolean aprobado, String mensaje, double cambio, String detalle) {
        this.aprobado = aprobado;
        this.mensaje = mensaje;
        this.cambio = cambio;
        this.detalle = detalle;
    }

    public static ResultadoPago aprobado(String detalle, double cambio) {
        return new ResultadoPago(true, "Pago aprobado", cambio, detalle);
    }

    public static ResultadoPago rechazado(String mensaje) {
        return new ResultadoPago(false, mensaje, 0, "");
    }

    public boolean isAprobado() { return aprobado; }
    public String getMensaje() { return mensaje; }
    public double getCambio() { return cambio; }
    public String getDetalle() { return detalle; }
}

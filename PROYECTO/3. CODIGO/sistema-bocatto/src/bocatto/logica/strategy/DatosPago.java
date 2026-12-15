package bocatto.logica.strategy;

/** Lo que el cajero ingresa en la pantalla de caja. Cada estrategia usa lo que necesita. */
public class DatosPago {
    private final double montoRecibido;
    private final String comprobante;

    public DatosPago(double montoRecibido, String comprobante) {
        this.montoRecibido = montoRecibido;
        this.comprobante = comprobante == null ? "" : comprobante.trim();
    }

    public double getMontoRecibido() { return montoRecibido; }
    public String getComprobante() { return comprobante; }
}

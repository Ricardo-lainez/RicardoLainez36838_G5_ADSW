package bocatto.modelo;

/**
 * Estados del pedido según la ERS. La cocina solo avanza en orden:
 * pendiente, en preparación, listo y listo para entregar. Caja lo deja en pagado.
 */
public enum EstadoPedido {
    PENDIENTE("pendiente"),
    EN_PREPARACION("en preparación"),
    LISTO("listo"),
    LISTO_PARA_ENTREGAR("listo para entregar"),
    PAGADO("pagado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }

    /** Siguiente estado que puede poner la cocina, o null si ya no avanza. */
    public EstadoPedido siguienteEnCocina() {
        switch (this) {
            case PENDIENTE: return EN_PREPARACION;
            case EN_PREPARACION: return LISTO;
            case LISTO: return LISTO_PARA_ENTREGAR;
            default: return null;
        }
    }

    public boolean sePuedeCobrar() {
        return this == LISTO || this == LISTO_PARA_ENTREGAR;
    }
}

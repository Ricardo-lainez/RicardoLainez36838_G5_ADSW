package bocatto.logica.strategy;

/**
 * Patrón Strategy: interfaz Estrategia.
 * Cada método de pago valida a su manera. ControlCobro no sabe cuál es, solo llama a pagar().
 */
public interface EstrategiaPago {

    String getNombre();

    ResultadoPago pagar(double total, DatosPago datos);
}

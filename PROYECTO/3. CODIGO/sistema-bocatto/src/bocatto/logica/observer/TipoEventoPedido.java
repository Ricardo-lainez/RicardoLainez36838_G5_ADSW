package bocatto.logica.observer;

/** Lo que le pasó al pedido. Cada observador decide si le interesa. */
public enum TipoEventoPedido {
    PEDIDO_REGISTRADO,
    ESTADO_CAMBIADO,
    PEDIDO_PAGADO
}

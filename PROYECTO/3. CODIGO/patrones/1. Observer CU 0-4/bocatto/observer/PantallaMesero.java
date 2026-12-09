package bocatto.observer;

/**
 * Observador agregado para probar la ventaja del patron: se suscribe en tiempo de ejecucion
 * y ningun control cambia. El mesero se entera cuando el pedido esta listo para entregar.
 */
public class PantallaMesero implements ObservadorPedido {
    @Override
    public void actualizar(EventoPedido evento) {
        if (evento.getTipo() == TipoEventoPedido.CAMBIO_ESTADO
                && "listo para entregar".equals(evento.getPedido().getEstado())) {
            System.out.println("   [Mesero] lleve el pedido #" + evento.getPedido().getId()
                    + " a la mesa " + evento.getPedido().getNumeroMesa());
        }
    }
}

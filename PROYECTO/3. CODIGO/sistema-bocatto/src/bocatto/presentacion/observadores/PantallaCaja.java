package bocatto.presentacion.observadores;

import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.modelo.EstadoPedido;

/** Observador concreto: la caja se entera cuando un pedido ya se puede cobrar. */
public class PantallaCaja extends PantallaObservadora {

    public PantallaCaja() {
        super("caja");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if (evento.getTipo() == TipoEventoPedido.ESTADO_CAMBIADO
                && evento.getPedido().getEstado() == EstadoPedido.LISTO) {
            avisar(evento, "Pedido #" + evento.getPedido().getId() + " (" + evento.getPedido().getOrigen()
                    + ") listo para cobrar");
        } else if (evento.getTipo() == TipoEventoPedido.PEDIDO_PAGADO) {
            avisar(evento, "Pedido #" + evento.getPedido().getId() + " pagado");
        }
    }
}

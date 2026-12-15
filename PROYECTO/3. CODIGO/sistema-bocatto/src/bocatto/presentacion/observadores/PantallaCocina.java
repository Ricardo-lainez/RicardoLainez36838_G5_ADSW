package bocatto.presentacion.observadores;

import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;

/** Observador concreto: la cocina se entera de cada pedido nuevo y de cada cambio de estado. */
public class PantallaCocina extends PantallaObservadora {

    public PantallaCocina() {
        super("cocina");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if (evento.getTipo() == TipoEventoPedido.PEDIDO_REGISTRADO) {
            avisar(evento, "Nuevo pedido #" + evento.getPedido().getId() + " de " + evento.getPedido().getOrigen());
        } else if (evento.getTipo() == TipoEventoPedido.ESTADO_CAMBIADO) {
            avisar(evento, "Pedido #" + evento.getPedido().getId() + " "
                    + evento.getPedido().getEstado().getEtiqueta());
        }
    }
}

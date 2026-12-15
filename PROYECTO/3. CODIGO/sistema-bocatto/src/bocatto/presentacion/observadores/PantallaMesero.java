package bocatto.presentacion.observadores;

import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.modelo.CanalPedido;
import bocatto.modelo.EstadoPedido;

/**
 * Observador concreto que se agregó sin tocar ningún control: el mesero se entera
 * cuando un pedido de mesa está listo para llevarlo. Es la ventaja del Observer.
 */
public class PantallaMesero extends PantallaObservadora {

    public PantallaMesero() {
        super("mesero");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if (evento.getTipo() == TipoEventoPedido.ESTADO_CAMBIADO
                && evento.getPedido().getCanal() != CanalPedido.TELEFONO
                && evento.getPedido().getEstado() == EstadoPedido.LISTO_PARA_ENTREGAR) {
            avisar(evento, "Lleva el pedido #" + evento.getPedido().getId() + " a la mesa "
                    + evento.getPedido().getNumeroMesa());
        }
    }
}

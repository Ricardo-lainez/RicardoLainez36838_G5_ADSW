package bocatto.presentacion.observadores;

import bocatto.logica.observer.EventoPedido;

/**
 * Observador concreto del CU 0-6: la pantalla del cliente recibe todos los cambios
 * y cada celular muestra solo el de su pedido. Así el cliente ve el estado en tiempo real.
 */
public class PantallaEstadoPedido extends PantallaObservadora {

    public PantallaEstadoPedido() {
        super("cliente");
    }

    @Override
    public void actualizar(EventoPedido evento) {
        avisar(evento, "Tu pedido #" + evento.getPedido().getId() + " está "
                + evento.getPedido().getEstado().getEtiqueta());
    }
}

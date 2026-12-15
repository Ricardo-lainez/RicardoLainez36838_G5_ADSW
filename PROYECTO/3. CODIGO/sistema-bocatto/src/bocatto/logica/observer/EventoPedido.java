package bocatto.logica.observer;

import bocatto.modelo.EstadoPedido;
import bocatto.modelo.Pedido;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** El aviso que la central entrega a cada observador. */
public class EventoPedido {
    private final TipoEventoPedido tipo;
    private final Pedido pedido;
    private final EstadoPedido estadoAnterior;
    private final String hora;

    public EventoPedido(TipoEventoPedido tipo, Pedido pedido, EstadoPedido estadoAnterior) {
        this.tipo = tipo;
        this.pedido = pedido;
        this.estadoAnterior = estadoAnterior;
        this.hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public String describir() {
        switch (tipo) {
            case PEDIDO_REGISTRADO:
                return "Pedido #" + pedido.getId() + " registrado (" + pedido.getOrigen() + ")";
            case PEDIDO_PAGADO:
                return "Pedido #" + pedido.getId() + " pagado con " + pedido.getMetodoPago();
            default:
                return "Pedido #" + pedido.getId() + " pasó de " + estadoAnterior.getEtiqueta()
                        + " a " + pedido.getEstado().getEtiqueta();
        }
    }

    public TipoEventoPedido getTipo() { return tipo; }
    public Pedido getPedido() { return pedido; }
    public EstadoPedido getEstadoAnterior() { return estadoAnterior; }
    public String getHora() { return hora; }
}

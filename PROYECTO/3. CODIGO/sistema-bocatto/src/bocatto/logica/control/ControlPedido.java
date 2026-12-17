package bocatto.logica.control;

import bocatto.datos.RepositorioConfiguracion;
import bocatto.datos.RepositorioPedido;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.modelo.*;

import java.util.List;

/** CU 0-1 / RF-02: el mesero registra el pedido de una mesa y lo envía a cocina. */
public class ControlPedido {
    private final RepositorioPedido repositorioPedido = new RepositorioPedido();
    private final RepositorioConfiguracion repositorioConfiguracion = new RepositorioConfiguracion();
    private final ValidadorProductos validador = new ValidadorProductos();

    public Resultado registrarPedido(int numeroMesa, List<ItemSolicitado> items, String observaciones, String usuario) {
        if (repositorioConfiguracion.buscarMesa(numeroMesa) == null) {
            return Resultado.error("Selecciona una mesa válida.");
        }
        List<LineaPedido> lineas;
        try {
            lineas = validador.armarLineas(items);
        } catch (IllegalArgumentException e) {
            return Resultado.error(e.getMessage());
        }
        Pedido pedido = new Pedido(repositorioPedido.siguienteId(), CanalPedido.MESA, numeroMesa,
                lineas, observaciones, usuario);
        repositorioPedido.guardar(pedido);
        CentralNotificaciones.obtener().publicar(new EventoPedido(TipoEventoPedido.PEDIDO_REGISTRADO, pedido, null));
        return Resultado.exito("Pedido #" + pedido.getId() + " registrado en estado pendiente", pedido);
    }

    /** El mesero deja la mesa libre cuando el cliente se va. Solo se puede si todos sus pedidos ya están pagados. */
    public Resultado liberarMesa(int numeroMesa) {
        List<Pedido> ocupando = repositorioPedido.buscarOcupandoMesa(numeroMesa);
        if (ocupando.isEmpty()) {
            return Resultado.error("La mesa " + numeroMesa + " ya está libre.");
        }
        for (Pedido p : ocupando) {
            if (p.getEstado() != EstadoPedido.PAGADO) {
                return Resultado.error("La mesa " + numeroMesa + " tiene el pedido #" + p.getId() + " sin cobrar. Primero se cobra en caja.");
            }
        }
        for (Pedido p : ocupando) {
            p.liberarMesa();
            repositorioPedido.actualizar(p);
        }
        return Resultado.exito("Mesa " + numeroMesa + " liberada. Ya se puede usar para otro cliente.", null);
    }
}

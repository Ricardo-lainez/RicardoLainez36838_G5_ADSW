package bocatto.logica.control;

import bocatto.datos.RepositorioConfiguracion;
import bocatto.datos.RepositorioPedido;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.modelo.*;

import java.util.ArrayList;
import java.util.List;

/** CU 0-3 / RF-04: el cliente escanea el QR de su mesa, ve el menú y hace su pedido. */
public class ControlPedidoQR {
    private final RepositorioPedido repositorioPedido = new RepositorioPedido();
    private final RepositorioConfiguracion repositorioConfiguracion = new RepositorioConfiguracion();
    private final ValidadorProductos validador = new ValidadorProductos();

    public Mesa identificarMesa(String codigoQR) {
        return repositorioConfiguracion.buscarMesaPorQR(codigoQR);
    }

    public List<Producto> obtenerMenu() {
        List<Producto> menu = new ArrayList<>();
        for (Producto p : repositorioConfiguracion.listarProductos()) {
            if (p.estaDisponible()) menu.add(p);
        }
        return menu;
    }

    public List<Promocion> obtenerPromocionesVigentes() {
        List<Promocion> vigentes = new ArrayList<>();
        for (Promocion p : repositorioConfiguracion.listarPromociones()) {
            if (p.estaVigente()) vigentes.add(p);
        }
        return vigentes;
    }

    public Resultado registrarPedidoQR(String codigoQR, List<ItemSolicitado> items, String observaciones) {
        Mesa mesa = identificarMesa(codigoQR);
        if (mesa == null) {
            return Resultado.error("El código QR no corresponde a ninguna mesa.");
        }
        List<LineaPedido> lineas;
        try {
            lineas = validador.armarLineas(items);
        } catch (IllegalArgumentException e) {
            return Resultado.error(e.getMessage());
        }
        Pedido pedido = new Pedido(repositorioPedido.siguienteId(), CanalPedido.QR, mesa.getNumero(),
                lineas, observaciones, "Cliente mesa " + mesa.getNumero());
        repositorioPedido.guardar(pedido);
        CentralNotificaciones.obtener().publicar(new EventoPedido(TipoEventoPedido.PEDIDO_REGISTRADO, pedido, null));
        return Resultado.exito("Tu pedido #" + pedido.getId() + " fue enviado a cocina", pedido);
    }
}

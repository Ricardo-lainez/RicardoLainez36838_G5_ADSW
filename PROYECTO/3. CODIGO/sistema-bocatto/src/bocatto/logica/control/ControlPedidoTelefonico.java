package bocatto.logica.control;

import bocatto.datos.RepositorioPedido;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.modelo.*;

import java.util.ArrayList;
import java.util.List;

/** CU 0-2 / RF-03: el operador registra un pedido que llegó por llamada. */
public class ControlPedidoTelefonico {
    private final RepositorioPedido repositorioPedido = new RepositorioPedido();
    private final ValidadorProductos validador = new ValidadorProductos();

    public Resultado registrarPedidoTelefonico(List<ItemSolicitado> items, String nombreCliente, String telefono,
                                               String tipoEntrega, String direccion, String observaciones,
                                               String usuario) {
        List<String> faltan = validarDatosObligatorios(nombreCliente, telefono, tipoEntrega, direccion);
        if (!faltan.isEmpty()) {
            return Resultado.faltanCampos("Faltan datos obligatorios del cliente.", faltan);
        }
        List<LineaPedido> lineas;
        try {
            lineas = validador.armarLineas(items);
        } catch (IllegalArgumentException e) {
            List<String> campos = new ArrayList<>();
            campos.add("productos");
            return Resultado.faltanCampos(e.getMessage(), campos);
        }
        Pedido pedido = new Pedido(repositorioPedido.siguienteId(), CanalPedido.TELEFONO, 0,
                lineas, observaciones, usuario);
        pedido.asignarDatosCliente(nombreCliente.trim(), telefono.trim(), tipoEntrega,
                "domicilio".equals(tipoEntrega) ? direccion.trim() : "Retiro en el local");
        repositorioPedido.guardar(pedido);
        CentralNotificaciones.obtener().publicar(new EventoPedido(TipoEventoPedido.PEDIDO_REGISTRADO, pedido, null));
        return Resultado.exito("Pedido #" + pedido.getId() + " enviado a cocina", pedido);
    }

    public List<String> validarDatosObligatorios(String nombre, String telefono, String tipoEntrega, String direccion) {
        List<String> faltan = new ArrayList<>();
        if (vacio(nombre)) faltan.add("nombre");
        if (vacio(telefono) || !telefono.trim().matches("0\\d{8,9}")) faltan.add("telefono");
        if (!"domicilio".equals(tipoEntrega) && !"retiro".equals(tipoEntrega)) faltan.add("tipoEntrega");
        if ("domicilio".equals(tipoEntrega) && vacio(direccion)) faltan.add("direccion");
        return faltan;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}

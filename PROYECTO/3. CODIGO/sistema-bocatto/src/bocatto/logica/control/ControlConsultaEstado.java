package bocatto.logica.control;

import bocatto.datos.RepositorioConfiguracion;
import bocatto.datos.RepositorioPedido;
import bocatto.modelo.Mesa;
import bocatto.modelo.Pedido;
import bocatto.modelo.Resultado;

/**
 * CU 0-6 / RF-07: el cliente consulta el estado de su pedido con el QR de su mesa
 * o con el número de pedido. La actualización en tiempo real llega por PantallaEstadoPedido (Observer).
 */
public class ControlConsultaEstado {
    private final RepositorioPedido repositorioPedido = new RepositorioPedido();
    private final RepositorioConfiguracion repositorioConfiguracion = new RepositorioConfiguracion();

    public Resultado consultarPorQR(String codigoQR) {
        Mesa mesa = repositorioConfiguracion.buscarMesaPorQR(codigoQR);
        if (mesa == null) {
            return Resultado.error("El código QR no es válido.");
        }
        Pedido pedido = repositorioPedido.ultimoDeMesa(mesa.getNumero());
        if (pedido == null) {
            return Resultado.error("La mesa " + mesa.getNumero() + " todavía no tiene pedidos.");
        }
        return Resultado.exito("Pedido encontrado", pedido);
    }

    public Resultado consultarPorNumero(String idPedido) {
        Pedido pedido = repositorioPedido.buscarPorId(idPedido);
        if (pedido == null) {
            return Resultado.error("No encontramos el pedido #" + idPedido + ".");
        }
        return Resultado.exito("Pedido encontrado", pedido);
    }
}

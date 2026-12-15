package bocatto.logica.control;

import bocatto.datos.RepositorioPedido;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.modelo.EstadoPedido;
import bocatto.modelo.Pedido;
import bocatto.modelo.Resultado;

import java.util.List;

/**
 * CU 0-4 / RF-05: el cocinero avanza el estado del pedido.
 * Aquí actúa el Observer: el control solo publica el cambio y la central avisa a todos.
 */
public class ControlPreparacion {
    private final RepositorioPedido repositorio = new RepositorioPedido();

    public List<Pedido> listarPendientes() {
        return repositorio.listarEnCocina();
    }

    public Resultado cambiarEstado(String idPedido, EstadoPedido nuevoEstado) {
        Pedido pedido = repositorio.buscarPorId(idPedido);
        if (pedido == null) {
            return Resultado.error("No existe el pedido #" + idPedido + ".");
        }
        EstadoPedido actual = pedido.getEstado();
        if (!validarSecuencia(actual, nuevoEstado)) {
            return Resultado.error("No se puede pasar de " + actual.getEtiqueta() + " a "
                    + (nuevoEstado == null ? "ese estado" : nuevoEstado.getEtiqueta())
                    + ". El sistema no permite saltar estados.");
        }
        pedido.cambiarEstado(nuevoEstado);
        repositorio.actualizar(pedido);
        CentralNotificaciones.obtener().publicar(new EventoPedido(TipoEventoPedido.ESTADO_CAMBIADO, pedido, actual));
        return Resultado.exito("Pedido #" + pedido.getId() + " ahora está " + nuevoEstado.getEtiqueta(), pedido);
    }

    public boolean validarSecuencia(EstadoPedido actual, EstadoPedido nuevo) {
        return nuevo != null && actual.siguienteEnCocina() == nuevo;
    }
}

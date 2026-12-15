package bocatto.logica.control;

import bocatto.datos.RepositorioPedido;
import bocatto.logica.BitacoraPatrones;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.TipoEventoPedido;
import bocatto.logica.strategy.*;
import bocatto.modelo.EstadoPedido;
import bocatto.modelo.Pedido;
import bocatto.modelo.Resultado;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CU 0-5 / RF-06: cobro en la caja.
 * Patrón Strategy: ControlCobro es el Contexto. Guarda las estrategias de pago y usa la que
 * escoge el cajero. La regla "solo se cobra un pedido listo" está una sola vez aquí.
 */
public class ControlCobro {
    private final RepositorioPedido repositorio = new RepositorioPedido();
    private final Map<String, EstrategiaPago> estrategias = new LinkedHashMap<>();

    public ControlCobro() {
        estrategias.put("efectivo", new PagoEfectivo());
        estrategias.put("digital", new PagoDigital());
        // Para aceptar tarjeta solo se agrega: estrategias.put("tarjeta", new PagoTarjeta());
    }

    public List<Pedido> buscarPedidosPorMesa(int numeroMesa) {
        return repositorio.buscarPorMesa(numeroMesa);
    }

    /** Pedidos que la caja ya puede cobrar (listo o listo para entregar). */
    public List<Pedido> listarPorCobrar() {
        List<Pedido> porCobrar = new ArrayList<>();
        for (Pedido p : repositorio.listarPedidos()) {
            if (validarPedidoListo(p)) porCobrar.add(p);
        }
        return porCobrar;
    }

    public Pedido buscarPedido(String idPedido) {
        return repositorio.buscarPorId(idPedido);
    }

    public Resultado registrarPago(String idPedido, String metodoPago, DatosPago datos) {
        Pedido pedido = repositorio.buscarPorId(idPedido);
        if (pedido == null) {
            return Resultado.error("No existe el pedido #" + idPedido + ".");
        }
        if (!validarPedidoListo(pedido)) {
            return Resultado.error("Solo se puede cobrar un pedido en estado listo. El pedido #"
                    + pedido.getId() + " está " + pedido.getEstado().getEtiqueta() + ".");
        }
        EstrategiaPago estrategia = estrategias.get(metodoPago);
        if (estrategia == null) {
            return Resultado.error("Selecciona un método de pago.");
        }
        BitacoraPatrones.strategy("ControlCobro usa " + estrategia.getClass().getSimpleName()
                + " para el pedido #" + pedido.getId() + String.format(" (total $%.2f)", pedido.calcularTotal()));
        ResultadoPago resultado = estrategia.pagar(pedido.calcularTotal(), datos);
        if (!resultado.isAprobado()) {
            BitacoraPatrones.strategy(estrategia.getClass().getSimpleName() + " rechazó el pago: " + resultado.getMensaje());
            return Resultado.error(resultado.getMensaje());
        }
        BitacoraPatrones.strategy(estrategia.getClass().getSimpleName() + " aprobó el pago: " + resultado.getDetalle());
        EstadoPedido anterior = pedido.getEstado();
        pedido.registrarPago(estrategia.getNombre(), resultado.getDetalle());
        repositorio.actualizar(pedido);
        CentralNotificaciones.obtener().publicar(new EventoPedido(TipoEventoPedido.PEDIDO_PAGADO, pedido, anterior));
        return Resultado.exito(resultado.getDetalle(), pedido);
    }

    public boolean validarPedidoListo(Pedido pedido) {
        return pedido.getEstado().sePuedeCobrar();
    }

    public Map<String, EstrategiaPago> getEstrategias() {
        return estrategias;
    }
}

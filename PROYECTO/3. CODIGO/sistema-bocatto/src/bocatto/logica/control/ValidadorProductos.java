package bocatto.logica.control;

import bocatto.datos.RepositorioConfiguracion;
import bocatto.modelo.LineaPedido;
import bocatto.modelo.Producto;

import java.util.ArrayList;
import java.util.List;

/**
 * Regla común de los tres canales de pedido (CU 0-1, 0-2 y 0-3):
 * al menos un producto, cantidades positivas y productos disponibles en el menú.
 */
class ValidadorProductos {
    private final RepositorioConfiguracion repositorio = new RepositorioConfiguracion();

    /** Devuelve las líneas del pedido o lanza IllegalArgumentException con el motivo. */
    List<LineaPedido> armarLineas(List<ItemSolicitado> items) {
        List<LineaPedido> lineas = new ArrayList<>();
        if (items != null) {
            for (ItemSolicitado item : items) {
                if (item.getCantidad() <= 0) continue;
                Producto producto = repositorio.buscarProducto(item.getIdProducto());
                if (producto == null) {
                    throw new IllegalArgumentException("Uno de los productos ya no existe en el menú.");
                }
                if (!producto.estaDisponible()) {
                    throw new IllegalArgumentException(producto.getNombre() + " no está disponible.");
                }
                lineas.add(new LineaPedido(producto, item.getCantidad()));
            }
        }
        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
        }
        return lineas;
    }
}

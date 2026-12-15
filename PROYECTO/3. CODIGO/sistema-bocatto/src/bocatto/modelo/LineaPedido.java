package bocatto.modelo;

import java.io.Serializable;

/** Un producto del pedido con su cantidad. Guarda el precio del momento de la venta. */
public class LineaPedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idProducto;
    private final String nombreProducto;
    private final double precioUnitario;
    private final int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        this.idProducto = producto.getId();
        this.nombreProducto = producto.getNombre();
        this.precioUnitario = producto.getPrecio();
        this.cantidad = cantidad;
    }

    public double getSubtotal() { return precioUnitario * cantidad; }
    public String getIdProducto() { return idProducto; }
    public String getNombreProducto() { return nombreProducto; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getCantidad() { return cantidad; }
}

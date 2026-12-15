package bocatto.logica.control;

/** Un producto y su cantidad, tal como llega desde la pantalla. */
public class ItemSolicitado {
    private final String idProducto;
    private final int cantidad;

    public ItemSolicitado(String idProducto, int cantidad) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
    }

    public String getIdProducto() { return idProducto; }
    public int getCantidad() { return cantidad; }
}

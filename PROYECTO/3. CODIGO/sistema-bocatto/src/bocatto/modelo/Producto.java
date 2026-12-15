package bocatto.modelo;

import java.io.Serializable;

/** Producto del menú digital (REQ002, REQ004 y REQ008). */
public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String nombre;
    private String categoria;
    private double precio;
    private boolean disponible;

    public Producto(String id, String nombre, String categoria, double precio, boolean disponible) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.disponible = disponible;
    }

    public void actualizarDatos(String nombre, String categoria, double precio, boolean disponible) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.disponible = disponible;
    }

    public boolean estaDisponible() { return disponible; }
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
}

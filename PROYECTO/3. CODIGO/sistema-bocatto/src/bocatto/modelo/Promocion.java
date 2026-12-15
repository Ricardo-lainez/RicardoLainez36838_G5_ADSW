package bocatto.modelo;

import java.io.Serializable;

/** Promoción que se muestra en el menú digital (REQ004 y REQ008). */
public class Promocion implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String descripcion;
    private boolean vigente;

    public Promocion(String id, String descripcion, boolean vigente) {
        this.id = id;
        this.descripcion = descripcion;
        this.vigente = vigente;
    }

    public void actualizar(String descripcion, boolean vigente) {
        this.descripcion = descripcion;
        this.vigente = vigente;
    }

    public boolean estaVigente() { return vigente; }
    public String getId() { return id; }
    public String getDescripcion() { return descripcion; }
}

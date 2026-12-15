package bocatto.modelo;

import java.io.Serializable;

/** Entidad Usuario del diagrama de clases REQ001. */
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombreUsuario;
    private final String contrasena;
    private final String nombreCompleto;
    private final Rol rol;

    public Usuario(String nombreUsuario, String contrasena, String nombreCompleto, Rol rol) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
    }

    public boolean validarContrasena(String contrasena) {
        return this.contrasena.equals(contrasena);
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public Rol getRol() { return rol; }
}

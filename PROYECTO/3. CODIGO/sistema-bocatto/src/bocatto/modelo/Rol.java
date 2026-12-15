package bocatto.modelo;

/** Roles del personal definidos en la ERS (RF-01). */
public enum Rol {
    MESERO("Mesero"),
    OPERADOR("Operador de llamadas"),
    COCINERO("Cocinero"),
    CAJERO("Cajero"),
    ADMINISTRADOR("Administrador");

    private final String nombre;

    Rol(String nombre) { this.nombre = nombre; }

    public String getNombre() { return nombre; }
}

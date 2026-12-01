package u3t2.modelo;

/**
 * Respuesta de cada operacion del CRUD.
 * La interfaz ya no tiene que adivinar si hubo error leyendo el texto: pregunta isExito().
 */
public class Resultado {
    private final boolean exito;
    private final String mensaje;

    private Resultado(boolean exito, String mensaje) {
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public static Resultado ok(String mensaje) { return new Resultado(true, mensaje); }
    public static Resultado error(String mensaje) { return new Resultado(false, mensaje); }

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }

    @Override
    public String toString() { return (exito ? "OK: " : "Error: ") + mensaje; }
}

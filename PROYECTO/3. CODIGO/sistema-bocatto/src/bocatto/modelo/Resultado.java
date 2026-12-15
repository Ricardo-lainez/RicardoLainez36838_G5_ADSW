package bocatto.modelo;

import java.util.ArrayList;
import java.util.List;

/** Respuesta de los controles: si salió bien, el mensaje y los campos que faltan. */
public class Resultado {
    private final boolean exito;
    private final String mensaje;
    private final List<String> camposFaltantes;
    private final Object dato;

    private Resultado(boolean exito, String mensaje, List<String> camposFaltantes, Object dato) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.camposFaltantes = camposFaltantes == null ? new ArrayList<String>() : camposFaltantes;
        this.dato = dato;
    }

    public static Resultado exito(String mensaje, Object dato) {
        return new Resultado(true, mensaje, null, dato);
    }

    public static Resultado error(String mensaje) {
        return new Resultado(false, mensaje, null, null);
    }

    public static Resultado faltanCampos(String mensaje, List<String> campos) {
        return new Resultado(false, mensaje, campos, null);
    }

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public List<String> getCamposFaltantes() { return camposFaltantes; }
    public Object getDato() { return dato; }
}

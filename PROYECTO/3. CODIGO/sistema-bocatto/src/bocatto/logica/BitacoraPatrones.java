package bocatto.logica;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Deja constancia de cada vez que actúa un patrón. Lo escribe en la consola del servidor
 * y lo manda al Monitor de patrones de la web, para que se vea en vivo en la exposición.
 */
public final class BitacoraPatrones {
    private static final int MAXIMO = 200;
    private static final LinkedList<String> historial = new LinkedList<>();
    private static final List<Consumer<String>> oyentes = new ArrayList<>();

    private BitacoraPatrones() { }

    public static void observer(String mensaje) { registrar("OBSERVER", mensaje); }

    public static void strategy(String mensaje) { registrar("STRATEGY", mensaje); }

    public static void sistema(String mensaje) { registrar("SISTEMA", mensaje); }

    public static synchronized void registrar(String patron, String mensaje) {
        String linea = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                + " [" + patron + "] " + mensaje;
        System.out.println(linea);
        historial.add(linea);
        if (historial.size() > MAXIMO) historial.removeFirst();
        for (Consumer<String> oyente : oyentes) oyente.accept(linea);
    }

    public static synchronized void agregarOyente(Consumer<String> oyente) { oyentes.add(oyente); }

    public static synchronized List<String> getHistorial() { return new ArrayList<>(historial); }
}

package bocatto.presentacion;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Mantiene abiertas las conexiones de las pantallas web (Server-Sent Events) por canal:
 * cocina, caja, mesero, cliente y monitor. Las pantallas observadoras escriben aquí y
 * el navegador se actualiza solo, sin recargar la página.
 */
public final class CanalesTiempoReal {
    private static final Map<String, CopyOnWriteArrayList<OutputStream>> canales = new ConcurrentHashMap<>();

    static {
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "latido-sse");
            t.setDaemon(true);
            return t;
        }).scheduleAtFixedRate(() -> {
            for (String canal : canales.keySet()) escribir(canal, ": latido\n\n");
        }, 15, 15, TimeUnit.SECONDS);
    }

    private CanalesTiempoReal() { }

    /** Deja abierta la conexión del navegador. El hilo queda esperando hasta que se cierre. */
    public static void conectar(String canal, HttpExchange intercambio) throws IOException {
        intercambio.getResponseHeaders().set("Content-Type", "text/event-stream; charset=utf-8");
        intercambio.getResponseHeaders().set("Cache-Control", "no-cache");
        intercambio.sendResponseHeaders(200, 0);
        OutputStream salida = intercambio.getResponseBody();
        salida.write("retry: 2000\n\n".getBytes(StandardCharsets.UTF_8));
        salida.flush();
        canales.computeIfAbsent(canal, k -> new CopyOnWriteArrayList<>()).add(salida);
        synchronized (salida) {
            try {
                salida.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void enviar(String canal, Object datos) {
        escribir(canal, "data: " + Json.escribir(datos) + "\n\n");
    }

    private static void escribir(String canal, String mensaje) {
        CopyOnWriteArrayList<OutputStream> lista = canales.get(canal);
        if (lista == null) return;
        byte[] bytes = mensaje.getBytes(StandardCharsets.UTF_8);
        for (OutputStream salida : lista) {
            try {
                salida.write(bytes);
                salida.flush();
            } catch (IOException e) {
                lista.remove(salida);
                synchronized (salida) {
                    salida.notifyAll();
                }
            }
        }
    }

    public static int conectados(String canal) {
        CopyOnWriteArrayList<OutputStream> lista = canales.get(canal);
        return lista == null ? 0 : lista.size();
    }
}

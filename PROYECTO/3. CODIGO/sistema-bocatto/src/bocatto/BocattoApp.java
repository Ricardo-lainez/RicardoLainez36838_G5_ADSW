package bocatto;

import bocatto.datos.AlmacenDatos;
import bocatto.logica.BitacoraPatrones;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.presentacion.CanalesTiempoReal;
import bocatto.presentacion.ServidorWeb;
import bocatto.presentacion.observadores.*;

import java.awt.Desktop;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.util.Collections;

/**
 * Sistema de Gestión de Pedidos Bocatto Valley - Grupo 5, NRC 36838.
 * Arranca el servidor web, suscribe las pantallas observadoras a la central y abre el navegador.
 */
public class BocattoApp {

    public static void main(String[] args) throws Exception {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        // Tildes bien en la consola de Windows (el .bat pone la consola en UTF-8)
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));

        System.out.println("==============================================================");
        System.out.println("  BOCATTO VALLEY - Sistema de Gestión de Pedidos (G5)");
        System.out.println("==============================================================");

        AlmacenDatos.obtener();
        BitacoraPatrones.agregarOyente(linea ->
                CanalesTiempoReal.enviar("monitor", Collections.singletonMap("linea", linea)));

        // Patrón Observer: las pantallas se suscriben una sola vez a la central.
        CentralNotificaciones central = CentralNotificaciones.obtener();
        central.suscribir(new PantallaCocina());
        central.suscribir(new PantallaCaja());
        central.suscribir(new PantallaEstadoPedido());
        central.suscribir(new PantallaMesero());

        ServidorWeb servidor = new ServidorWeb(puerto);
        servidor.iniciar();

        String local = "http://localhost:" + puerto;
        System.out.println();
        System.out.println("  Sistema listo en:      " + local);
        System.out.println("  Desde el celular (WiFi): " + servidor.urlRed());
        System.out.println("  Para detenerlo cierra esta ventana o presiona Ctrl + C.");
        System.out.println("--------------------------------------------------------------");

        if (!"no".equals(System.getProperty("abrirNavegador"))) {
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(local));
                }
            } catch (Exception | Error ignorada) {
                // si no se puede abrir el navegador, el usuario entra con la dirección de arriba
            }
        }
    }
}

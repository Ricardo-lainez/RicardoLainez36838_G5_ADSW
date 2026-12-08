package U2TI1.logica.mediator;

import U2TI1.modelo.Estudiante;

/**
 * Mediator concreto (colega): muestra un aviso en consola por cada cambio.
 * Es util para ver el flujo de mensajes del mediador sin abrir la interfaz.
 */
public class ColegaNotificacion extends Colega {

    private String ultimaNotificacion = "Sin notificaciones";

    public ColegaNotificacion(Mediador mediador) {
        super(mediador);
    }

    @Override
    public String getNombre() { return "Notificacion"; }

    @Override
    public void recibir(String tipo, Estudiante estudiante, String mensaje) {
        contarRecibido();
        ultimaNotificacion = "Notificacion [" + tipo + "]: " + mensaje;
        System.out.println("   " + ultimaNotificacion);
    }

    public String getUltimaNotificacion() {
        return ultimaNotificacion;
    }
}

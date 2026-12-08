package u3t2.logica.observer;

/** Observer concreto 2 de 3: imprime un aviso en la consola. */
public class ObservadorNotificacionEstudiante implements ObservadorEstudiante {
    private String ultimaNotificacion = "Sin notificaciones";

    @Override
    public void actualizar(EventoEstudiante evento) {
        ultimaNotificacion = "Notificacion: estudiante " + evento.getTipo().name().toLowerCase()
                + " -> " + evento.getEstudiante();
        System.out.println("   " + ultimaNotificacion);
    }

    public String getUltimaNotificacion() {
        return ultimaNotificacion;
    }
}

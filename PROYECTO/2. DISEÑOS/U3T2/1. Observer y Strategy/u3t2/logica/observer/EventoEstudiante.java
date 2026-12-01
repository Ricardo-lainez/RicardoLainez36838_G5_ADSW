package u3t2.logica.observer;

import u3t2.modelo.Estudiante;

/** Observer: el aviso que reciben los observadores. Dice que paso y a quien. */
public class EventoEstudiante {
    private final TipoEventoEstudiante tipo;
    private final Estudiante estudiante;  // copia del estudiante, no el original
    private final String mensaje;

    public EventoEstudiante(TipoEventoEstudiante tipo, Estudiante estudiante, String mensaje) {
        this.tipo = tipo;
        this.estudiante = estudiante;
        this.mensaje = mensaje;
    }

    public TipoEventoEstudiante getTipo() { return tipo; }
    public Estudiante getEstudiante() { return estudiante; }
    public String getMensaje() { return mensaje; }
}

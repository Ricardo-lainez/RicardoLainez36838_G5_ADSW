package u3t2.logica.observer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Observer concreto 1 de 3: anota cada evento en una bitacora con la hora. */
public class ObservadorAuditoriaEstudiante implements ObservadorEstudiante {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final List<String> bitacora = new ArrayList<>();

    @Override
    public void actualizar(EventoEstudiante evento) {
        // solo anota, no sabe nada de como funciona el CRUD
        bitacora.add(LocalTime.now().format(HORA) + " [" + evento.getTipo() + "] " + evento.getMensaje());
    }

    public List<String> getBitacora() {
        return new ArrayList<>(bitacora);
    }
}

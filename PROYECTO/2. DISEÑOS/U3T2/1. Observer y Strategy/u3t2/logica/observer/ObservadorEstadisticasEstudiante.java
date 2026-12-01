package u3t2.logica.observer;

import u3t2.modelo.Estudiante;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Observer concreto 3 de 3: lleva la cuenta de aprobados y no aprobados.
 * No pregunta al repositorio, arma sus numeros solo con los avisos que le llegan.
 */
public class ObservadorEstadisticasEstudiante implements ObservadorEstudiante {
    // ID -> promedio de cada estudiante que conoce
    private final Map<String, Double> promedios = new LinkedHashMap<>();

    @Override
    public void actualizar(EventoEstudiante evento) {
        Estudiante e = evento.getEstudiante();
        if (evento.getTipo() == TipoEventoEstudiante.ELIMINADO) {
            promedios.remove(e.getId());
        } else {
            promedios.put(e.getId(), e.getPromedio());  // registrado o actualizado: guarda el promedio nuevo
        }
    }

    public int getTotal() { return promedios.size(); }

    public int getAprobados() {
        return (int) promedios.values().stream().filter(p -> p >= Estudiante.NOTA_APROBACION).count();
    }

    public int getNoAprobados() { return getTotal() - getAprobados(); }

    public double getPromedioGeneral() {
        return promedios.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
}

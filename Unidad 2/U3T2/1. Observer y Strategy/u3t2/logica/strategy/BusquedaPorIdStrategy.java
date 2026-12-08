package u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.util.List;
import java.util.stream.Collectors;

/** Strategy de busqueda 1 de 2: por el ID completo o por una parte (ej. 434). */
public class BusquedaPorIdStrategy implements EstrategiaBusquedaEstudiante {
    @Override
    public List<Estudiante> buscar(List<Estudiante> estudiantes, String criterio) {
        String texto = criterio.trim().toUpperCase();  // los ID se guardan en mayusculas
        return estudiantes.stream()
                .filter(e -> e.getId().contains(texto))
                .collect(Collectors.toList());
    }

    @Override
    public String getNombre() { return "por ID"; }
}

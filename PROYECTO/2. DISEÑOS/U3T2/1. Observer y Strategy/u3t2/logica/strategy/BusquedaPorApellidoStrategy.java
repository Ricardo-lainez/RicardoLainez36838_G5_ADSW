package u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.text.Normalizer;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Strategy de busqueda 2 de 2: por una parte de los apellidos.
 * No importan mayusculas ni tildes: "trivino" encuentra a "Triviño".
 */
public class BusquedaPorApellidoStrategy implements EstrategiaBusquedaEstudiante {
    @Override
    public List<Estudiante> buscar(List<Estudiante> estudiantes, String criterio) {
        String texto = sinTildes(criterio);
        return estudiantes.stream()
                .filter(e -> sinTildes(e.getApellidos()).contains(texto))
                .collect(Collectors.toList());
    }

    private static String sinTildes(String t) {
        // separa la letra de su tilde y borra la tilde
        return Normalizer.normalize(t.trim().toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    @Override
    public String getNombre() { return "por Apellido"; }
}

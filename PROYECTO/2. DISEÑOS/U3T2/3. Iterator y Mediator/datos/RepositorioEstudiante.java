package U2TI1.datos;

import U2TI1.modelo.Estudiante;

import java.util.ArrayList;
import java.util.List;

/**
 * CAPA: Datos
 * Responsabilidad: almacenar y gestionar la coleccion de estudiantes en memoria.
 * No aplica reglas de negocio ni validaciones; solo guarda, busca y devuelve.
 *
 * Como Estudiante es inmutable, actualizar significa reemplazar el objeto por
 * otro nuevo con el mismo id.
 */
public class RepositorioEstudiante {

    private final List<Estudiante> estudiantes = new ArrayList<>();

    public boolean existeId(String id) {
        return estudiantes.stream().anyMatch(e -> e.getId().equals(id));
    }

    public void guardar(Estudiante estudiante) {
        estudiantes.add(estudiante);
    }

    public Estudiante buscarPorId(String id) {
        return estudiantes.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /** Reemplaza el estudiante con el mismo id por los nuevos datos. */
    public boolean actualizar(Estudiante estudiante) {
        for (int i = 0; i < estudiantes.size(); i++) {
            if (estudiantes.get(i).getId().equals(estudiante.getId())) {
                estudiantes.set(i, estudiante);
                return true;
            }
        }
        return false;
    }

    public boolean eliminar(String id) {
        return estudiantes.removeIf(e -> e.getId().equals(id));
    }

    public int contar() {
        return estudiantes.size();
    }

    /** Copia defensiva: nadie puede modificar la lista interna desde afuera. */
    public List<Estudiante> listarTodos() {
        return new ArrayList<>(estudiantes);
    }
}

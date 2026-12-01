package u3t2.datos;

import u3t2.modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

/**
 * CAPA: Datos
 * Guarda los estudiantes en memoria. No valida nada, eso lo hace el control.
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
        return estudiantes.stream().filter(e -> e.getId().equals(id)).findFirst().orElse(null);
    }

    public void actualizar(Estudiante datos) {
        Estudiante e = buscarPorId(datos.getId());
        if (e != null) {
            e.setApellidos(datos.getApellidos());
            e.setNombres(datos.getNombres());
            e.setEmail(datos.getEmail());
            e.setNotaP1(datos.getNotaP1());
            e.setNotaP2(datos.getNotaP2());
            e.setNotaP3(datos.getNotaP3());
        }
    }

    public void eliminar(String id) {
        estudiantes.removeIf(e -> e.getId().equals(id));
    }

    // copia de la lista para que nadie la cambie desde afuera
    public List<Estudiante> listarTodos() {
        return new ArrayList<>(estudiantes);
    }
}

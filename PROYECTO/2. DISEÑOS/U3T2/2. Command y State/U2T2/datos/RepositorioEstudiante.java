package U2T2.datos;

import U2T2.modelo.Estudiante;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Almacenamiento en memoria. Las copias protegen los registros y el historial. */
public class RepositorioEstudiante {
    private final Map<String, Estudiante> estudiantes = new LinkedHashMap<>();
    public boolean existeId(String id) { return estudiantes.containsKey(id); }
    public void guardar(Estudiante estudiante) { estudiantes.put(estudiante.getId(), estudiante.copiar()); }
    public Estudiante buscarPorId(String id) {
        Estudiante e = estudiantes.get(id);
        return e == null ? null : e.copiar();
    }
    public void actualizar(Estudiante estudiante) {
        if (existeId(estudiante.getId())) guardar(estudiante);
    }
    public void eliminar(String id) { estudiantes.remove(id); }
    public List<Estudiante> listarTodos() {
        List<Estudiante> lista = new ArrayList<>();
        estudiantes.values().forEach(e -> lista.add(e.copiar()));
        return lista;
    }
}

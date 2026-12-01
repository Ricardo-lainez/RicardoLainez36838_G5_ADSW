package U2T2.logica;

import U2T2.datos.RepositorioEstudiante;
import U2T2.modelo.Estudiante;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Receptor de Command: coordina el CRUD. El modelo administra su estado académico. */
public class ControlEstudiante {
    private final RepositorioEstudiante repo = new RepositorioEstudiante();

    public String agregarEstudiante(String id, String apellidos, String nombres, String email,
                                    BigDecimal p1, BigDecimal p2, BigDecimal p3) {
        try {
            Estudiante estudiante = new Estudiante(id, apellidos, nombres, email, p1, p2, p3);
            if (repo.existeId(estudiante.getId())) return "Error: Ya existe un estudiante con ese ID.";
            repo.guardar(estudiante);
            return "Agregado exitosamente: " + estudiante.getId();
        } catch (IllegalArgumentException e) { return "Error: " + e.getMessage(); }
    }

    public String actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                       BigDecimal p1, BigDecimal p2, BigDecimal p3) {
        Estudiante existente = obtenerCopia(id);
        if (existente == null) return "Error: No existe un estudiante con ese ID.";
        try {
            existente.actualizarDatos(apellidos, nombres, email, p1, p2, p3);
            repo.actualizar(existente);
            return "Actualizado exitosamente: " + existente.getId();
        } catch (IllegalArgumentException e) { return "Error: " + e.getMessage(); }
    }

    public String eliminarEstudiante(String id) {
        String limpio = normalizarId(id);
        if (!repo.existeId(limpio)) return "Error: No existe un estudiante con ese ID.";
        repo.eliminar(limpio);
        return "Eliminado exitosamente: " + limpio;
    }

    public List<Estudiante> listarTodos() { return repo.listarTodos(); }
    public List<Estudiante> listarNoAprobados() {
        return repo.listarTodos().stream().filter(e -> !e.estaAprobado()).collect(Collectors.toList());
    }
    /** Búsqueda directa, sin patrón Strategy. */
    public List<Estudiante> buscarEstudiantes(String criterio) {
        String texto = criterio == null ? "" : criterio.trim().toLowerCase(Locale.ROOT);
        return repo.listarTodos().stream().filter(e ->
                e.getId().toLowerCase(Locale.ROOT).contains(texto)
                || e.getApellidos().toLowerCase(Locale.ROOT).contains(texto)
                || e.getNombres().toLowerCase(Locale.ROOT).contains(texto)
                || e.getEmail().contains(texto)).collect(Collectors.toList());
    }
    public String normalizarId(String id) { return id == null ? "" : id.trim().toUpperCase(Locale.ROOT); }
    public boolean validarId(String id) { return id != null && id.matches("L[0-9]{8}"); }
    public Estudiante obtenerCopia(String id) { return repo.buscarPorId(normalizarId(id)); }

    public String revertirRegistro(String id) {
        if (!repo.existeId(normalizarId(id))) return "No se pudo deshacer: el estudiante ya no existe.";
        repo.eliminar(normalizarId(id));
        return "Registro deshecho: " + normalizarId(id);
    }
    public String revertirActualizacion(Estudiante anterior) {
        if (anterior == null || !repo.existeId(anterior.getId())) return "No se pudo deshacer: el estudiante ya no existe.";
        repo.actualizar(anterior);
        return "Actualización deshecha: " + anterior.getId();
    }
    public String revertirEliminacion(Estudiante eliminado) {
        if (eliminado == null || repo.existeId(eliminado.getId())) return "No se pudo deshacer: el ID ya está ocupado.";
        repo.guardar(eliminado);
        return "Eliminación deshecha: " + eliminado.getId();
    }
}

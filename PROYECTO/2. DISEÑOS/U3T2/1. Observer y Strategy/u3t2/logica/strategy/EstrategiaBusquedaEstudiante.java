package u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.util.List;

/**
 * Strategy: interfaz comun de las busquedas.
 * El control solo conoce esta interfaz, no sabe si busca por ID o por apellido.
 */
public interface EstrategiaBusquedaEstudiante {
    List<Estudiante> buscar(List<Estudiante> estudiantes, String criterio);  // cada clase lo hace a su manera
    String getNombre();  // nombre corto para la pantalla
}

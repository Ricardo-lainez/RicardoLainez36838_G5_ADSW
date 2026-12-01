package u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.util.List;

/**
 * Strategy: interfaz comun de los reportes.
 * Cada estrategia decide que estudiantes entran en el reporte y en que orden.
 * El control solo conoce esta interfaz, no las clases concretas.
 */
public interface EstrategiaReporte {
    List<Estudiante> seleccionar(List<Estudiante> estudiantes);  // el algoritmo que cambia
    String getTitulo();   // titulo que sale en el reporte
    String getNombre();   // nombre corto para la pantalla
}

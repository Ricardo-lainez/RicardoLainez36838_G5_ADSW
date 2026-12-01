package u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Strategy concreta 1 de 2: solo los aprobados (promedio 14 o mas), del mejor promedio al menor. */
public class ReporteAprobadosStrategy implements EstrategiaReporte {
    @Override
    public List<Estudiante> seleccionar(List<Estudiante> estudiantes) {
        return estudiantes.stream()
                .filter(Estudiante::isAprobado)
                .sorted(Comparator.comparingDouble(Estudiante::getPromedio).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public String getTitulo() { return "Reporte de estudiantes aprobados"; }

    @Override
    public String getNombre() { return "Aprobados"; }
}

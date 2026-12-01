package u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Strategy concreta 2 de 2: solo los no aprobados (promedio menor a 14), del mas bajo al mas alto. */
public class ReporteNoAprobadosStrategy implements EstrategiaReporte {
    @Override
    public List<Estudiante> seleccionar(List<Estudiante> estudiantes) {
        return estudiantes.stream()
                .filter(e -> !e.isAprobado())
                .sorted(Comparator.comparingDouble(Estudiante::getPromedio))  // primero el que esta mas lejos de 14
                .collect(Collectors.toList());
    }

    @Override
    public String getTitulo() { return "Reporte de estudiantes no aprobados"; }

    @Override
    public String getNombre() { return "No aprobados"; }
}

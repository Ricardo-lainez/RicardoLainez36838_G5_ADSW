zpackage u3t2.logica.strategy;

import u3t2.modelo.Estudiante;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * El reporte ya armado: la lista que eligio la estrategia y su resumen.
 * Es igual para cualquier estrategia, solo cambia que estudiantes trae.
 */
public class Reporte {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final String titulo;
    private final String estrategia;
    private final List<Estudiante> estudiantes;
    private final int totalRegistrados;
    private final String fecha;

    public Reporte(String titulo, String estrategia, List<Estudiante> estudiantes, int totalRegistrados) {
        this.titulo = titulo;
        this.estrategia = estrategia;
        this.estudiantes = new ArrayList<>(estudiantes);
        this.totalRegistrados = totalRegistrados;
        this.fecha = LocalDateTime.now().format(FECHA);
    }

    public String getTitulo() { return titulo; }
    public String getEstrategia() { return estrategia; }
    public List<Estudiante> getEstudiantes() { return new ArrayList<>(estudiantes); }
    public int getTotal() { return estudiantes.size(); }
    public int getTotalRegistrados() { return totalRegistrados; }
    public String getFecha() { return fecha; }

    public double getPromedioGrupo() {
        return estudiantes.stream().mapToDouble(Estudiante::getPromedio).average().orElse(0);
    }

    public double getPromedioMasAlto() {
        return estudiantes.stream().mapToDouble(Estudiante::getPromedio).max().orElse(0);
    }

    public double getPromedioMasBajo() {
        return estudiantes.stream().mapToDouble(Estudiante::getPromedio).min().orElse(0);
    }

    /** Porcentaje del curso que entra en este reporte. */
    public double getPorcentaje() {
        return totalRegistrados == 0 ? 0 : getTotal() * 100.0 / totalRegistrados;
    }

    /** El reporte en texto plano, para la consola o para guardarlo en un .txt. */
    public String aTexto() {
        StringBuilder sb = new StringBuilder();
        String linea = "-".repeat(104) + "\n";
        sb.append(titulo.toUpperCase()).append("\n");
        sb.append("Generado: ").append(fecha).append("   Estrategia: ").append(estrategia).append("\n");
        sb.append(linea);
        sb.append(String.format("%-3s %-11s %-34s %-28s %6s %6s %6s %8s%n",
                "#", "ID", "Apellidos y nombres", "Email", "P1", "P2", "P3", "Promedio"));
        sb.append(linea);
        int n = 1;
        for (Estudiante e : estudiantes) {
            sb.append(String.format("%-3d %-11s %-34s %-28s %6.2f %6.2f %6.2f %8.2f%n", n++, e.getId(),
                    recortar(e.getNombreCompleto(), 34), recortar(e.getEmail(), 28),
                    e.getNotaP1(), e.getNotaP2(), e.getNotaP3(), e.getPromedio()));
        }
        if (estudiantes.isEmpty()) sb.append("No hay estudiantes en este reporte.\n");
        sb.append(linea);
        sb.append(String.format("Estudiantes en el reporte: %d de %d registrados (%.1f%%)%n",
                getTotal(), totalRegistrados, getPorcentaje()));
        if (!estudiantes.isEmpty()) {
            sb.append(String.format("Promedio del grupo: %.2f   Mas alto: %.2f   Mas bajo: %.2f%n",
                    getPromedioGrupo(), getPromedioMasAlto(), getPromedioMasBajo()));
        }
        return sb.toString();
    }

    private static String recortar(String t, int max) {
        return t.length() <= max ? t : t.substring(0, max - 1) + ".";
    }
}

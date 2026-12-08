package U2TI1.modelo;

import java.util.Locale;
import java.util.Objects;

/**
 * CAPA: Modelo
 * Responsabilidad: representar la entidad Estudiante con todos sus campos.
 *
 * Campos: id, apellidos, nombres, email, notaP1, notaP2, notaP3.
 * Campos calculados (el usuario NO los edita):
 *   - promedio  = (notaP1 + notaP2 + notaP3) / 3, con 2 decimales.
 *   - resultado = "Aprobado" si promedio >= 14, en caso contrario "No aprobado".
 *
 * La clase es inmutable: para actualizar un estudiante se crea uno nuevo con
 * los mismos datos cambiados. Asi el promedio y el resultado nunca quedan
 * desincronizados con las notas.
 */
public class Estudiante {

    /** Nota minima para aprobar. */
    public static final double NOTA_MINIMA_APROBACION = 14.0;
    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 20.0;

    private final String id;
    private final String apellidos;
    private final String nombres;
    private final String email;
    private final double notaP1;
    private final double notaP2;
    private final double notaP3;
    private final double promedio;   // calculado
    private final String resultado;  // calculado

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3) {
        this.id = id;
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        this.promedio = redondear2((notaP1 + notaP2 + notaP3) / 3.0);
        this.resultado = promedio >= NOTA_MINIMA_APROBACION ? "Aprobado" : "No aprobado";
    }

    /** Redondea a 2 decimales de forma estable. */
    public static double redondear2(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public double getNotaP1() { return notaP1; }
    public double getNotaP2() { return notaP2; }
    public double getNotaP3() { return notaP3; }
    public double getPromedio() { return promedio; }
    public String getResultado() { return resultado; }

    /** Nombre completo para mostrar en pantalla. */
    public String getNombreCompleto() {
        return apellidos + " " + nombres;
    }

    public boolean isAprobado() {
        return promedio >= NOTA_MINIMA_APROBACION;
    }

    /** Promedio con exactamente 2 decimales, listo para mostrar o exportar. */
    public String getPromedioFormateado() {
        return String.format(Locale.US, "%.2f", promedio);
    }

    /** Formatea una nota con 2 decimales. */
    public static String formatearNota(double nota) {
        return String.format(Locale.US, "%.2f", nota);
    }

    /** Copia usada por la capa de logica para guardar el estado anterior (deshacer). */
    public Estudiante copiar() {
        return new Estudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override
    public String toString() {
        return "Estudiante [ID=" + id
                + ", Apellidos=" + apellidos
                + ", Nombres=" + nombres
                + ", Email=" + email
                + ", P1=" + formatearNota(notaP1)
                + ", P2=" + formatearNota(notaP2)
                + ", P3=" + formatearNota(notaP3)
                + ", Promedio=" + getPromedioFormateado()
                + ", Resultado=" + resultado + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Estudiante that = (Estudiante) o;
        return Double.compare(that.notaP1, notaP1) == 0
                && Double.compare(that.notaP2, notaP2) == 0
                && Double.compare(that.notaP3, notaP3) == 0
                && Objects.equals(id, that.id)
                && Objects.equals(apellidos, that.apellidos)
                && Objects.equals(nombres, that.nombres)
                && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }
}

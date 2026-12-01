package u3t2.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * CAPA: Modelo
 * Estudiante con ID ESPE, apellidos, nombres, email y las notas de los tres parciales.
 * El promedio y el resultado no se guardan: se calculan con las notas, asi nunca quedan desactualizados.
 */
public class Estudiante {
    public static final double NOTA_MINIMA = 0;
    public static final double NOTA_MAXIMA = 20;
    public static final double NOTA_APROBACION = 14;

    private final String id;  // final: el ID no cambia despues de crear al estudiante
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3) {
        this.id = id;
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
    }

    /** (P1 + P2 + P3) / 3 redondeado a 2 decimales. Es static para usarlo tambien en el formulario. */
    public static double calcularPromedio(double p1, double p2, double p3) {
        return BigDecimal.valueOf(p1 + p2 + p3)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /** "Aprobado" si el promedio es 14 o mas, si no "No aprobado". */
    public static String calcularResultado(double promedio) {
        return promedio >= NOTA_APROBACION ? "Aprobado" : "No aprobado";
    }

    // el promedio lo calcula el sistema, el usuario no lo edita (no hay setPromedio)
    public double getPromedio() { return calcularPromedio(notaP1, notaP2, notaP3); }
    public String getResultado() { return calcularResultado(getPromedio()); }
    public boolean isAprobado() { return getPromedio() >= NOTA_APROBACION; }

    public String getId() { return id; }  // sin set a proposito
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getNotaP1() { return notaP1; }
    public void setNotaP1(double notaP1) { this.notaP1 = notaP1; }
    public double getNotaP2() { return notaP2; }
    public void setNotaP2(double notaP2) { this.notaP2 = notaP2; }
    public double getNotaP3() { return notaP3; }
    public void setNotaP3(double notaP3) { this.notaP3 = notaP3; }

    public String getNombreCompleto() { return apellidos + " " + nombres; }

    /** Copia para pasarla en los eventos, asi un observador no puede cambiar el original. */
    public Estudiante copiar() {
        return new Estudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override
    public String toString() {
        return id + " " + getNombreCompleto() + " | promedio " + String.format("%.2f", getPromedio()) + " | " + getResultado();
    }
}

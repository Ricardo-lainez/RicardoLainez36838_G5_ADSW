package U2T2.modelo;

import U2T2.logica.state.EstadoAcademico;
import U2T2.logica.state.NoAprobado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/** Contexto de State. El promedio y el resultado solo cambian al modificar las notas. */
public final class Estudiante {
    private final String id;
    private String apellidos;
    private String nombres;
    private String email;
    private BigDecimal notaP1, notaP2, notaP3, promedio;
    private EstadoAcademico estado = new NoAprobado();

    public Estudiante(String id, String apellidos, String nombres, String email,
                      BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        String limpio = id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
        if (!limpio.matches("L[0-9]{8}")) {
            throw new IllegalArgumentException("ID inválido. Use L seguida de 8 dígitos (ej. L00434011).");
        }
        this.id = limpio;
        actualizarDatos(apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    /** Valida todo antes de modificar, para evitar actualizaciones parciales. */
    public void actualizarDatos(String apellidos, String nombres, String email,
                               BigDecimal p1, BigDecimal p2, BigDecimal p3) {
        if (apellidos == null || apellidos.trim().isEmpty())
            throw new IllegalArgumentException("Los apellidos son obligatorios.");
        if (nombres == null || nombres.trim().isEmpty())
            throw new IllegalArgumentException("Los nombres son obligatorios.");
        String correo = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!correo.matches("[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@espe\\.edu\\.ec"))
            throw new IllegalArgumentException("Ingrese un email válido con dominio @espe.edu.ec.");
        validarNota(p1, "P1");
        validarNota(p2, "P2");
        validarNota(p3, "P3");
        this.apellidos = apellidos.trim();
        this.nombres = nombres.trim();
        this.email = correo;
        notaP1 = p1;
        notaP2 = p2;
        notaP3 = p3;
        promedio = calcularPromedio(p1, p2, p3);
        estado = estado.actualizar(promedio);
    }

    public static BigDecimal calcularPromedio(BigDecimal p1, BigDecimal p2, BigDecimal p3) {
        validarNota(p1, "P1");
        validarNota(p2, "P2");
        validarNota(p3, "P3");
        return p1.add(p2).add(p3).divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);
    }

    private static void validarNota(BigDecimal nota, String parcial) {
        if (nota == null || nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(new BigDecimal("20")) > 0)
            throw new IllegalArgumentException("La nota " + parcial + " es obligatoria y debe estar entre 0 y 20.");
    }

    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public BigDecimal getNotaP1() { return notaP1; }
    public BigDecimal getNotaP2() { return notaP2; }
    public BigDecimal getNotaP3() { return notaP3; }
    public BigDecimal getPromedio() { return promedio; }
    public String getResultado() { return estado.getNombre(); }
    public boolean estaAprobado() { return estado.estaAprobado(); }
    public EstadoAcademico getEstado() { return estado; }

    public Estudiante copiar() {
        return new Estudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override public String toString() {
        return id + " | " + apellidos + " " + nombres + " | " + email + " | "
                + notaP1 + " | " + notaP2 + " | " + notaP3 + " | " + promedio + " | " + getResultado();
    }
    @Override public boolean equals(Object otro) {
        if (!(otro instanceof Estudiante)) return false;
        Estudiante e = (Estudiante) otro;
        return id.equals(e.id) && apellidos.equals(e.apellidos) && nombres.equals(e.nombres)
                && email.equals(e.email) && notaP1.equals(e.notaP1)
                && notaP2.equals(e.notaP2) && notaP3.equals(e.notaP3);
    }
    @Override public int hashCode() { return Objects.hash(id, apellidos, nombres, email, notaP1, notaP2, notaP3); }
}

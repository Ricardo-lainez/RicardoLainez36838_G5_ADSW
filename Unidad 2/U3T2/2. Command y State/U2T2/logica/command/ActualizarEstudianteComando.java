package U2T2.logica.command;

import U2T2.logica.ControlEstudiante;
import U2T2.modelo.Estudiante;
import java.math.BigDecimal;

/** Command concreto: Actualizar con los datos académicos completos. */
public class ActualizarEstudianteComando implements ComandoEstudiante {
    private final ControlEstudiante receptor;
    private final String id, apellidos, nombres, email;
    private final BigDecimal p1, p2, p3;
    private boolean exitoso;
    private Estudiante anterior;

    public ActualizarEstudianteComando(ControlEstudiante receptor, String id, String apellidos,
                                   String nombres, String email, BigDecimal p1, BigDecimal p2, BigDecimal p3) {
        this.receptor = receptor;
        this.id = id;
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }
    @Override public String ejecutar() {
        anterior = receptor.obtenerCopia(id);
        String resultado = receptor.actualizarEstudiante(id, apellidos, nombres, email, p1, p2, p3);
        exitoso = !resultado.startsWith("Error");
        return resultado;
    }
    @Override public String deshacer() { return receptor.revertirActualizacion(anterior); }
    @Override public boolean fueExitoso() { return exitoso; }
    @Override public String getDescripcion() { return "Actualizar ID " + id; }
}

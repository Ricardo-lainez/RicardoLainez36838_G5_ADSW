package U2T2.logica.command;

import U2T2.logica.ControlEstudiante;
import java.math.BigDecimal;

/** Command concreto: Registrar con los datos académicos completos. */
public class RegistrarEstudianteComando implements ComandoEstudiante {
    private final ControlEstudiante receptor;
    private final String id, apellidos, nombres, email;
    private final BigDecimal p1, p2, p3;
    private boolean exitoso;

    public RegistrarEstudianteComando(ControlEstudiante receptor, String id, String apellidos,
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
        String resultado = receptor.agregarEstudiante(id, apellidos, nombres, email, p1, p2, p3);
        exitoso = !resultado.startsWith("Error");
        return resultado;
    }
    @Override public String deshacer() { return receptor.revertirRegistro(id); }
    @Override public boolean fueExitoso() { return exitoso; }
    @Override public String getDescripcion() { return "Registrar ID " + id; }
}

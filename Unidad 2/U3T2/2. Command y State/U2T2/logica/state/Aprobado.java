package U2T2.logica.state;

import java.math.BigDecimal;

public final class Aprobado implements EstadoAcademico {
    @Override public EstadoAcademico actualizar(BigDecimal promedio) {
        return promedio.compareTo(NOTA_MINIMA) < 0 ? new NoAprobado() : this;
    }
    @Override public String getNombre() { return "Aprobado"; }
    @Override public boolean estaAprobado() { return true; }
}

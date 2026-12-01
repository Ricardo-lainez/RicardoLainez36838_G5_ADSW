package U2T2.logica.state;

import java.math.BigDecimal;

public final class NoAprobado implements EstadoAcademico {
    @Override public EstadoAcademico actualizar(BigDecimal promedio) {
        return promedio.compareTo(NOTA_MINIMA) >= 0 ? new Aprobado() : this;
    }
    @Override public String getNombre() { return "No aprobado"; }
    @Override public boolean estaAprobado() { return false; }
}

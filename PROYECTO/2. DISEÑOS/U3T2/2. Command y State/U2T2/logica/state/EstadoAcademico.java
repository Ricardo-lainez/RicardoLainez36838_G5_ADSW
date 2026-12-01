package U2T2.logica.state;

import java.math.BigDecimal;

/** State: comportamiento y transición del resultado académico. */
public interface EstadoAcademico {
    BigDecimal NOTA_MINIMA = new BigDecimal("14.00");
    EstadoAcademico actualizar(BigDecimal promedio);
    String getNombre();
    boolean estaAprobado();
}

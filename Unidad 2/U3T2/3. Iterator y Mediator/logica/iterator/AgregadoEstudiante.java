package U2TI1.logica.iterator;

/**
 * Iterator: contrato del agregado (la coleccion que sabe crear iteradores).
 * El cliente pide un iterador y recorre; no conoce listas ni indices internos.
 */
public interface AgregadoEstudiante {
    /** Iterador que recorre todos los estudiantes. */
    IteradorEstudiante crearIterador();

    /** Iterador que recorre solo los estudiantes aprobados. */
    IteradorEstudiante crearIteradorAprobados();

    /** Iterador que recorre solo los estudiantes reprobados. */
    IteradorEstudiante crearIteradorReprobados();
}

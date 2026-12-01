package U2TI1.logica.iterator;

import U2TI1.modelo.Estudiante;

/**
 * Iterator: contrato de recorrido de la coleccion de estudiantes.
 * Permite recorrer uno por uno sin exponer la lista interna del repositorio.
 */
public interface IteradorEstudiante {
    boolean haySiguiente();
    Estudiante siguiente();
    void reiniciar();
}

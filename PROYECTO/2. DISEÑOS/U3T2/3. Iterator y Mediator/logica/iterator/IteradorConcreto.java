package U2TI1.logica.iterator;

import U2TI1.modelo.Estudiante;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator concreto 1 de 2: recorre todos los estudiantes en orden de registro.
 * Trabaja sobre una copia de la lista, asi que no modifica la coleccion original.
 */
public class IteradorConcreto implements IteradorEstudiante {

    private final List<Estudiante> estudiantes;
    private int cursor = 0;

    public IteradorConcreto(List<Estudiante> estudiantes) {
        this.estudiantes = estudiantes;
    }

    @Override
    public boolean haySiguiente() {
        return cursor < estudiantes.size();
    }

    @Override
    public Estudiante siguiente() {
        if (!haySiguiente()) {
            throw new NoSuchElementException("No hay mas estudiantes por recorrer.");
        }
        return estudiantes.get(cursor++);
    }

    @Override
    public void reiniciar() {
        cursor = 0;
    }
}

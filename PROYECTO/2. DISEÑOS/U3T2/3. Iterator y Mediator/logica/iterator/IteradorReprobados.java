package U2TI1.logica.iterator;

import U2TI1.modelo.Estudiante;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator concreto 3 de 3: recorre solo los estudiantes reprobados.
 * Es otro algoritmo de recorrido sobre la misma coleccion, sin exponerla:
 * el cliente usa exactamente el mismo contrato (haySiguiente / siguiente).
 */
public class IteradorReprobados implements IteradorEstudiante {

    private final List<Estudiante> estudiantes;
    private int cursor = 0;

    public IteradorReprobados(List<Estudiante> estudiantes) {
        this.estudiantes = estudiantes;
    }

    /** Salta los que no estan reprobados hasta dejar el cursor en el proximo valido. */
    private void avanzarHastaReprobado() {
        while (cursor < estudiantes.size() && estudiantes.get(cursor).isAprobado()) {
            cursor++;
        }
    }

    @Override
    public boolean haySiguiente() {
        avanzarHastaReprobado();
        return cursor < estudiantes.size();
    }

    @Override
    public Estudiante siguiente() {
        if (!haySiguiente()) {
            throw new NoSuchElementException("No hay mas estudiantes reprobados por recorrer.");
        }
        return estudiantes.get(cursor++);
    }

    @Override
    public void reiniciar() {
        cursor = 0;
    }
}

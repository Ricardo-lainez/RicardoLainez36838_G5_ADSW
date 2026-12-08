package U2TI1.logica.iterator;

import U2TI1.modelo.Estudiante;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator concreto 2 de 2: recorre solo los estudiantes aprobados.
 * Es otro algoritmo de recorrido sobre la misma coleccion, sin exponerla:
 * el cliente usa exactamente el mismo contrato (haySiguiente / siguiente).
 */
public class IteradorAprobados implements IteradorEstudiante {

    private final List<Estudiante> estudiantes;
    private int cursor = 0;

    public IteradorAprobados(List<Estudiante> estudiantes) {
        this.estudiantes = estudiantes;
    }

    /** Salta los que no estan aprobados hasta dejar el cursor en el proximo valido. */
    private void avanzarHastaAprobado() {
        while (cursor < estudiantes.size() && !estudiantes.get(cursor).isAprobado()) {
            cursor++;
        }
    }

    @Override
    public boolean haySiguiente() {
        avanzarHastaAprobado();
        return cursor < estudiantes.size();
    }

    @Override
    public Estudiante siguiente() {
        if (!haySiguiente()) {
            throw new NoSuchElementException("No hay mas estudiantes aprobados por recorrer.");
        }
        return estudiantes.get(cursor++);
    }

    @Override
    public void reiniciar() {
        cursor = 0;
    }
}

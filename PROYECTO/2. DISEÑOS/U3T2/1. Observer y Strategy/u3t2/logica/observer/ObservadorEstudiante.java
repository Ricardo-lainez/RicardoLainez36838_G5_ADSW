package u3t2.logica.observer;

/** Observer: contrato de todos los observadores. Cada uno decide que hace con el aviso. */
public interface ObservadorEstudiante {
    void actualizar(EventoEstudiante evento);
}

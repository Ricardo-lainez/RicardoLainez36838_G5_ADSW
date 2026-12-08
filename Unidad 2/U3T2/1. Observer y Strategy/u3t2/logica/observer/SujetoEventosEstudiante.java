package u3t2.logica.observer;

/** Observer: contrato del sujeto. Suscribe, quita y avisa a los observadores. */
public interface SujetoEventosEstudiante {
    void agregarObservador(ObservadorEstudiante observador);
    void quitarObservador(ObservadorEstudiante observador);
    void notificarObservadores(EventoEstudiante evento);
}

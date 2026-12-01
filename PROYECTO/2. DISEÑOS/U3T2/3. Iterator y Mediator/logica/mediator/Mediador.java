package U2TI1.logica.mediator;

import U2TI1.modelo.Estudiante;

/**
 * Mediator: contrato del mediador central.
 * Los colegas no se conocen entre si: solo hablan con el mediador, y el mediador
 * reparte los mensajes a los demas colegas.
 */
public interface Mediador {
    void registrar(Colega colega);
    void notificar(Colega origen, String tipo, Estudiante estudiante, String mensaje);
}

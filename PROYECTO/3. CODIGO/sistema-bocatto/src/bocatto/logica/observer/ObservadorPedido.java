package bocatto.logica.observer;

/**
 * Patrón Observer: interfaz Observador.
 * Cada pantalla que quiera enterarse de los cambios del pedido la implementa.
 */
public interface ObservadorPedido {

    void actualizar(EventoPedido evento);

    String getNombre();
}

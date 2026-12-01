package U2TI1.logica.mediator;

/**
 * Mediator: clase base de todos los colegas.
 * Guarda la referencia al mediador (el unico canal de comunicacion) y cuenta
 * cuantos mensajes ha recibido, para poder mostrarlo en la interfaz.
 *
 * Al construirse, el colega se registra automaticamente en el mediador.
 */
public abstract class Colega {

    protected final Mediador mediador;
    private int recibidos = 0;

    protected Colega(Mediador mediador) {
        this.mediador = mediador;
        if (mediador != null) {
            mediador.registrar(this);
        }
    }

    public abstract String getNombre();

    /** Cada colega decide que hacer cuando el mediador le entrega un mensaje. */
    public abstract void recibir(String tipo, U2TI1.modelo.Estudiante estudiante, String mensaje);

    /** Envia un mensaje al mediador; el mediador lo reparte a los demas colegas. */
    protected void enviar(String tipo, U2TI1.modelo.Estudiante estudiante, String mensaje) {
        if (mediador != null) {
            mediador.notificar(this, tipo, estudiante, mensaje);
        }
    }

    protected void contarRecibido() {
        recibidos++;
    }

    public int getRecibidos() {
        return recibidos;
    }
}

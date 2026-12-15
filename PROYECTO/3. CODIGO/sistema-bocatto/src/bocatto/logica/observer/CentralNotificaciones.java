package bocatto.logica.observer;

import bocatto.logica.BitacoraPatrones;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Patrón Observer: Sujeto.
 * Los controles solo publican el evento aquí. La central avisa a todas las pantallas suscritas,
 * así ningún control necesita conocer a la cocina, a la caja ni al cliente.
 */
public final class CentralNotificaciones {
    private static final CentralNotificaciones INSTANCIA = new CentralNotificaciones();

    private final List<ObservadorPedido> observadores = new CopyOnWriteArrayList<>();

    private CentralNotificaciones() { }

    public static CentralNotificaciones obtener() {
        return INSTANCIA;
    }

    public void suscribir(ObservadorPedido observador) {
        observadores.add(observador);
        BitacoraPatrones.observer(observador.getNombre() + " se suscribió a la central");
    }

    public void desuscribir(ObservadorPedido observador) {
        observadores.remove(observador);
    }

    public void publicar(EventoPedido evento) {
        BitacoraPatrones.observer("Central publica: " + evento.describir()
                + " -> avisa a " + observadores.size() + " observadores");
        for (ObservadorPedido observador : observadores) {
            observador.actualizar(evento);
        }
    }

    public List<ObservadorPedido> getObservadores() {
        return observadores;
    }
}

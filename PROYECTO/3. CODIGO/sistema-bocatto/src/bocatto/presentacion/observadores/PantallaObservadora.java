package bocatto.presentacion.observadores;

import bocatto.logica.BitacoraPatrones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.ObservadorPedido;
import bocatto.presentacion.CanalesTiempoReal;
import bocatto.presentacion.Mapeador;

import java.util.LinkedHashMap;
import java.util.Map;

/** Base de las pantallas observadoras: mandan el aviso a su canal web. */
abstract class PantallaObservadora implements ObservadorPedido {
    private final String canal;

    PantallaObservadora(String canal) {
        this.canal = canal;
    }

    @Override
    public String getNombre() {
        return getClass().getSimpleName();
    }

    /** Envía el aviso a todas las pestañas abiertas de esta pantalla. */
    protected void avisar(EventoPedido evento, String mensaje) {
        BitacoraPatrones.observer(getNombre() + " recibió el aviso: " + mensaje);
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("tipo", evento.getTipo().name());
        datos.put("mensaje", mensaje);
        datos.put("hora", evento.getHora());
        datos.put("pedido", Mapeador.pedido(evento.getPedido()));
        CanalesTiempoReal.enviar(canal, datos);
    }
}

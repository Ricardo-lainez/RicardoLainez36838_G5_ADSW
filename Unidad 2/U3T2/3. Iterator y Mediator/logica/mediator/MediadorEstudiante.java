package U2TI1.logica.mediator;

import U2TI1.modelo.Estudiante;

import java.util.ArrayList;
import java.util.List;

/**
 * Mediator concreto: guarda la lista de colegas registrados y reparte cada
 * mensaje a todos, excepto al colega que lo origino.
 */
public class MediadorEstudiante implements Mediador {

    private final List<Colega> colegas = new ArrayList<>();
    private String ultimoTipo = "-";
    private String ultimoMensaje = "Sin mensajes";

    @Override
    public void registrar(Colega colega) {
        if (colega != null && !colegas.contains(colega)) {
            colegas.add(colega);  // evita registros duplicados
        }
    }

    @Override
    public void notificar(Colega origen, String tipo, Estudiante estudiante, String mensaje) {
        ultimoTipo = tipo;
        ultimoMensaje = mensaje;
        for (Colega colega : colegas) {
            if (colega != origen) {   // el que envia no se notifica a si mismo
                colega.recibir(tipo, estudiante, mensaje);
            }
        }
    }

    public List<Colega> getColegas() {
        return new ArrayList<>(colegas);
    }

    public String getUltimoTipo() { return ultimoTipo; }
    public String getUltimoMensaje() { return ultimoMensaje; }
}

package U2TI1.logica.mediator;

import U2TI1.modelo.Estudiante;

import java.util.ArrayList;
import java.util.List;

/**
 * Mediator concreto (colega): guarda en una bitacora cada cambio del CRUD.
 * Solo conoce al mediador, no al control ni a los demas colegas.
 */
public class ColegaAuditoria extends Colega {

    private final List<String> bitacora = new ArrayList<>();

    public ColegaAuditoria(Mediador mediador) {
        super(mediador);
    }

    @Override
    public String getNombre() { return "Auditoria"; }

    @Override
    public void recibir(String tipo, Estudiante estudiante, String mensaje) {
        contarRecibido();
        bitacora.add("[" + tipo + "] " + mensaje);
    }

    public List<String> getBitacora() {
        return new ArrayList<>(bitacora);
    }
}

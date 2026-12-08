package U2TI1.logica.mediator;

import U2TI1.modelo.Estudiante;

/**
 * Mediator concreto (colega): cuando el mediador le avisa un cambio, ejecuta
 * una accion de refresco (por ejemplo, volver a pintar la tabla del CRUD).
 * Asi la vista no depende del control: solo escucha al mediador.
 */
public class ColegaVista extends Colega {

    private final Runnable alCambiar;
    private String ultimoTipo = "-";

    public ColegaVista(Mediador mediador, Runnable alCambiar) {
        super(mediador);
        this.alCambiar = alCambiar;
    }

    @Override
    public String getNombre() { return "Vista"; }

    @Override
    public void recibir(String tipo, Estudiante estudiante, String mensaje) {
        contarRecibido();
        ultimoTipo = tipo;
        if (alCambiar != null) {
            alCambiar.run();
        }
    }

    public String getUltimoTipo() {
        return ultimoTipo;
    }
}

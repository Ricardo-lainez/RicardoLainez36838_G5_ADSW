package u3t2.presentacion;

import u3t2.logica.ControlEstudiante;
import u3t2.logica.observer.ObservadorAuditoriaEstudiante;
import u3t2.logica.observer.ObservadorEstadisticasEstudiante;
import u3t2.logica.observer.ObservadorNotificacionEstudiante;
import u3t2.logica.strategy.BusquedaPorApellidoStrategy;
import u3t2.logica.strategy.BusquedaPorIdStrategy;
import u3t2.logica.strategy.ReporteAprobadosStrategy;
import u3t2.logica.strategy.ReporteNoAprobadosStrategy;
import u3t2.modelo.Resultado;

/**
 * Prueba por consola de los dos patrones. Los datos son de prueba,
 * la interfaz grafica arranca vacia para registrar a mano.
 */
public class PruebaPatronesObserverStrategy {
    public static void main(String[] args) {
        ControlEstudiante control = new ControlEstudiante();
        ObservadorAuditoriaEstudiante auditoria = new ObservadorAuditoriaEstudiante();
        ObservadorNotificacionEstudiante notificacion = new ObservadorNotificacionEstudiante();
        ObservadorEstadisticasEstudiante estadisticas = new ObservadorEstadisticasEstudiante();

        System.out.println("=== OBSERVER: se suscriben 3 observadores ===");
        control.agregarObservador(auditoria);
        control.agregarObservador(notificacion);
        control.agregarObservador(estadisticas);

        System.out.println("\n=== Registro de estudiantes de prueba ===");
        mostrar(control.registrar("L00000001", "Prueba Uno", "Ana", "ana.prueba@espe.edu.ec", 16, 15, 17));
        mostrar(control.registrar("L00000002", "Prueba Dos", "Luis", "luis.prueba@espe.edu.ec", 12, 13, 11));
        mostrar(control.registrar("L00000003", "Prueba Tres", "Sara", "sara.prueba@espe.edu.ec", 14, 14, 14));
        mostrar(control.registrar("L00000004", "Prueba Cuatro", "Juan", "juan.prueba@espe.edu.ec", 10, 9.5, 12));

        System.out.println("\n=== Validaciones (no se registran, nadie recibe aviso) ===");
        mostrar(control.registrar("L00000001", "Repetido", "Id", "id@espe.edu.ec", 10, 10, 10));
        mostrar(control.registrar("L00000007", "Correo", "Malo", "correo-sin-arroba", 10, 10, 10));
        mostrar(control.registrar("L00000008", "Correo", "Externo", "externo@gmail.com", 10, 10, 10));
        mostrar(control.registrar("L00000005", "Nota", "Alta", "nota@espe.edu.ec", 21, 10, 10));
        mostrar(control.registrar("L00000006", "", "Sin apellido", "x@espe.edu.ec", 10, 10, 10));

        System.out.println("\n=== Actualizar: Luis sube sus notas y pasa a aprobado ===");
        mostrar(control.actualizar("L00000002", "Prueba Dos", "Luis", "luis.prueba@espe.edu.ec", 15, 14, 16));

        System.out.println("\n=== Estadisticas que armo el observador solo con los avisos ===");
        System.out.println("Total " + estadisticas.getTotal() + " | aprobados " + estadisticas.getAprobados()
                + " | no aprobados " + estadisticas.getNoAprobados()
                + " | promedio general " + String.format("%.2f", estadisticas.getPromedioGeneral()));

        System.out.println("\n=== STRATEGY de busqueda: mismo metodo buscarEstudiantes() ===");
        control.cambiarEstrategiaBusqueda(new BusquedaPorIdStrategy());
        System.out.println("Por ID '0003': " + control.buscarEstudiantes("0003"));
        control.cambiarEstrategiaBusqueda(new BusquedaPorApellidoStrategy());
        System.out.println("Por apellido 'prueba d': " + control.buscarEstudiantes("prueba d"));

        System.out.println("\n=== STRATEGY de reporte: mismo metodo generarReporte(), dos estrategias ===");
        control.cambiarEstrategiaReporte(new ReporteAprobadosStrategy());
        System.out.println(control.generarReporte().aTexto());
        control.cambiarEstrategiaReporte(new ReporteNoAprobadosStrategy());
        System.out.println(control.generarReporte().aTexto());

        System.out.println("=== Bitacora de auditoria ===");
        auditoria.getBitacora().forEach(l -> System.out.println("  " + l));
    }

    private static void mostrar(Resultado r) {
        System.out.println(r);
    }
}

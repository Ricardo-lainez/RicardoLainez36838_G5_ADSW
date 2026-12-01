package U2TI1.presentacion;

import U2TI1.logica.ControlEstudiante;
import U2TI1.logica.iterator.IteradorEstudiante;
import U2TI1.logica.mediator.ColegaAuditoria;
import U2TI1.logica.mediator.ColegaNotificacion;
import U2TI1.logica.mediator.MediadorEstudiante;
import U2TI1.modelo.Estudiante;

/**
 * CAPA: Presentacion
 * Prueba por consola de los patrones Iterator y Mediator, y del reporte PDF.
 */
public class PruebaPatrones {

    public static void main(String[] args) {
        MediadorEstudiante mediador = new MediadorEstudiante();
        ControlEstudiante control = new ControlEstudiante(mediador);
        ColegaAuditoria auditoria = new ColegaAuditoria(mediador);
        ColegaNotificacion notificacion = new ColegaNotificacion(mediador);

        System.out.println("=== MEDIATOR: registrar (el control envia, el mediador reparte) ===");
        control.agregarEstudiante("L00434011", "Torres", "Ana", "ana@espe.edu.ec", 20, 19, 18);
        control.agregarEstudiante("L00434012", "Perez", "Luis", "luis@espe.edu.ec", 10, 8, 12);
        control.agregarEstudiante("L00434013", "Andrade", "Maria", "maria@espe.edu.ec", 14, 15, 13);

        System.out.println("\n=== ITERATOR: recorrido de todos ===");
        IteradorEstudiante todos = control.crearIterador();
        int i = 1;
        while (todos.haySiguiente()) {
            System.out.println("   " + i++ + ". " + todos.siguiente());
        }

        System.out.println("\n=== ITERATOR: recorrido solo de aprobados ===");
        IteradorEstudiante aprobados = control.crearIteradorAprobados();
        int j = 1;
        int cuentaAprobados = 0;
        while (aprobados.haySiguiente()) {
            System.out.println("   " + j++ + ". " + aprobados.siguiente().getNombreCompleto());
            cuentaAprobados++;
        }
        System.out.println("   Aprobados encontrados: " + cuentaAprobados);

        System.out.println("\n=== ITERATOR: recorrido solo de reprobados ===");
        IteradorEstudiante reprobados = control.crearIteradorReprobados();
        int k = 1;
        int cuentaReprobados = 0;
        while (reprobados.haySiguiente()) {
            System.out.println("   " + k++ + ". " + reprobados.siguiente().getNombreCompleto());
            cuentaReprobados++;
        }
        System.out.println("   Reprobados encontrados: " + cuentaReprobados);

        System.out.println("\n=== ITERATOR: reiniciar y volver a recorrer ===");
        aprobados.reiniciar();
        System.out.println("   Primero otra vez: " + aprobados.siguiente().getNombreCompleto());

        System.out.println("\n=== MEDIATOR: actualizar y eliminar ===");
        control.actualizarEstudiante("L00434012", "Perez", "Luis", "luis@espe.edu.ec", 16, 17, 15);
        control.eliminarEstudiante("L00434013");

        System.out.println("\n=== MEDIATOR: estado de los colegas ===");
        System.out.println("   Colegas registrados en el mediador: " + mediador.getColegas().size());
        System.out.println("   Auditoria recibio: " + auditoria.getRecibidos() + " avisos");
        System.out.println("   Notificacion recibio: " + notificacion.getRecibidos() + " avisos");
        System.out.println("   Ultimo mensaje del mediador: " + mediador.getUltimoMensaje());

        System.out.println("\n=== MEDIATOR: bitacora (solo guarda mensajes) ===");
        auditoria.getBitacora().forEach(l -> System.out.println("   " + l));

        System.out.println("\n=== REPORTE PDF ===");
        try {
            Estudiante primero = control.listarTodos().get(0);
            System.out.println("   Estudiante de muestra: " + primero);
            java.io.File destino = new java.io.File("reporte_ejemplo.pdf");
            U2TI1.pdf.GeneradorReportePDF.generar(destino, control.listarTodos());
            System.out.println("   PDF generado en: " + destino.getAbsolutePath());
        } catch (Exception ex) {
            System.out.println("   Error al generar el PDF: " + ex.getMessage());
        }
    }
}

package U2TI1.presentacion;

import U2TI1.logica.ControlEstudiante;
import U2TI1.logica.mediator.ColegaAuditoria;
import U2TI1.logica.mediator.MediadorEstudiante;

/**
 * CAPA: Presentacion
 * Prueba por consola del CRUD y de todas las validaciones del enunciado.
 */
public class PruebaCrudEstudiantes {

    public static void main(String[] args) {
        MediadorEstudiante mediador = new MediadorEstudiante();
        ControlEstudiante control = new ControlEstudiante(mediador);
        new ColegaAuditoria(mediador);  // inscribe un colega en el mediador

        System.out.println("=== REGISTRO VALIDO ===");
        System.out.println(control.agregarEstudiante("L00434011", "Torres", "Ana Maria",
                "ana.torres@espe.edu.ec", 18.5, 15.0, 20.0));   // promedio 17.83 -> Aprobado
        System.out.println(control.agregarEstudiante("L00434012", "Perez", "Luis",
                "luis@espe.edu.ec", 10.0, 12.0, 11.0));          // promedio 11.00 -> No aprobado
        System.out.println(control.agregarEstudiante("L00434018", "Gomez", "Carlos",
                "carlos@gmail.com", 15.0, 14.0, 16.0));           // correo gmail valido

        System.out.println("\n=== VALIDACIONES ===");
        System.out.println(control.agregarEstudiante("", "Sin", "ID", "a@espe.edu.ec", 10, 10, 10));
        System.out.println(control.agregarEstudiante("L123", "Id", "Corto", "b@espe.edu.ec", 10, 10, 10));
        System.out.println(control.agregarEstudiante("L00434013", "  ", "Nombres", "c@espe.edu.ec", 10, 10, 10));
        System.out.println(control.agregarEstudiante("L00434014", "Apellidos", "", "d@espe.edu.ec", 10, 10, 10));
        System.out.println(control.agregarEstudiante("L00434015", "Mail", "Malo", "correo-invalido", 10, 10, 10));
        System.out.println(control.agregarEstudiante("L00434016", "Mail", "Dominio", "correo@gmail", 10, 10, 10));
        System.out.println(control.agregarEstudiante("L00434017", "Notas", "Altas",
                "notas@espe.edu.ec", 21, 10, 10));
        System.out.println(control.agregarEstudiante("L00434011", "Duplicado", "ID",
                "dup@espe.edu.ec", 15, 15, 15));

        System.out.println("\n=== LISTADO ===");
        control.listarTodos().forEach(System.out::println);

        System.out.println("\n=== ACTUALIZAR (L00434012, ahora aprueba) ===");
        System.out.println(control.actualizarEstudiante("L00434012", "Perez", "Luis Alberto",
                "luis.perez@espe.edu.ec", 16, 15, 18));

        System.out.println("\n=== ELIMINAR ===");
        System.out.println(control.eliminarEstudiante("L00434011"));
        System.out.println(control.eliminarEstudiante("L99999999"));

        System.out.println("\n=== LISTA FINAL ===");
        control.listarTodos().forEach(System.out::println);
    }
}

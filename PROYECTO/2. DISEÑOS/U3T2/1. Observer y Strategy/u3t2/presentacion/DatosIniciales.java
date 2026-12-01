package u3t2.presentacion;

import u3t2.logica.ControlEstudiante;

/**
 * Estudiantes que se cargan al abrir el programa.
 * Se registran con el mismo metodo del CRUD, asi pasan por las validaciones
 * y los observadores reciben el aviso como en un registro normal.
 */
public class DatosIniciales {
    public static void cargar(ControlEstudiante control) {
        control.registrar("L00434011", "Padilla Triviño", "Marco Adrian", "adrianpadilla824@espe.edu.ec", 18.5, 17.9, 19.7);
        control.registrar("L00987867", "Lainez Suarez", "Ricardo Andres", "riquidevoradordemundos824@espe.edu.ec", 13.7, 12.2, 10.02);
        control.registrar("L00213245", "Gomez Quinoaliza", "Joffrin Esteban", "jofrin123@espe.edu.ec", 19, 17, 19);
        control.registrar("L00867564", "Toscano Pala", "Damian Edgar", "elking123@espe.edu.ec", 12, 11, 9.32);
        control.registrar("L00267349", "Sigsha Blacio", "Julio Goat", "julito1234@espe.edu.ec", 18, 13, 11);
    }
}

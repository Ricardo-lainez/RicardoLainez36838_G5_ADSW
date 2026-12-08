package U2T2.presentacion;

import U2T2.logica.ControlEstudiante;
import U2T2.logica.command.*;
import U2T2.logica.state.*;
import U2T2.modelo.Estudiante;
import static U2T2.presentacion.PruebaCrudEstudiantes.*;

/** Verifica transiciones State, Command y restauración del reporte al deshacer. */
public class PruebaPatronesComportamiento {
    public static void main(String[] args) {
        Estudiante contexto = new Estudiante("L00434011", "Torres", "Ana", "ana@espe.edu.ec", n("0"), n("0"), n("0"));
        verificar(contexto.getEstado() instanceof NoAprobado, "State inicial");
        contexto.actualizarDatos("Torres", "Ana", "ana@espe.edu.ec", n("14"), n("14"), n("14"));
        verificar(contexto.getEstado() instanceof Aprobado, "Transición a aprobado");
        contexto.actualizarDatos("Torres", "Ana", "ana@espe.edu.ec", n("20"), n("20"), n("20"));
        verificar(contexto.getEstado() instanceof Aprobado, "Permanecer aprobado");
        contexto.actualizarDatos("Torres", "Ana", "ana@espe.edu.ec", n("13"), n("13"), n("13"));
        verificar(contexto.getEstado() instanceof NoAprobado, "Transición a no aprobado");
        ControlEstudiante c = new ControlEstudiante();
        InvocadorComandos i = new InvocadorComandos();
        verificar(i.deshacerUltimo().startsWith("No hay"), "Historial vacío");
        i.ejecutar(new RegistrarEstudianteComando(c, "L00434011", "Torres", "Ana", "ana@espe.edu.ec", n("10"), n("11"), n("12")));
        Estudiante anterior = c.obtenerCopia("L00434011");
        i.ejecutar(new RegistrarEstudianteComando(c, "L00434011", "X", "Y", "x@espe.edu.ec", n("1"), n("1"), n("1")));
        verificar(i.verHistorial().size() == 1, "Registro fallido fuera del historial");
        i.ejecutar(new ActualizarEstudianteComando(c, "L00434011", "Vega", "Ana María", "am@espe.edu.ec", n("20"), n("20"), n("20")));
        verificar(c.listarNoAprobados().isEmpty(), "Reporte tras aprobar");
        i.ejecutar(new ActualizarEstudianteComando(c, "L00434011", "Vega", "Ana", "am@gmail.com", n("0"), n("0"), n("0")));
        verificar(i.verHistorial().size() == 2 && c.obtenerCopia("L00434011").estaAprobado(), "Actualización fallida atómica");
        i.deshacerUltimo();
        verificar(c.obtenerCopia("L00434011").equals(anterior) && c.listarNoAprobados().size() == 1, "Deshacer restaura todos los campos y el estado");
        i.ejecutar(new EliminarEstudianteComando(c, "L00434011"));
        verificar(c.listarTodos().isEmpty() && c.listarNoAprobados().isEmpty(), "Eliminar quita del reporte");
        i.ejecutar(new EliminarEstudianteComando(c, "L99999999"));
        verificar(i.verHistorial().size() == 2, "Eliminación fallida fuera del historial");
        i.deshacerUltimo();
        verificar(c.obtenerCopia("L00434011").equals(anterior) && c.listarNoAprobados().size() == 1, "Deshacer eliminación");
        i.deshacerUltimo();
        verificar(c.listarTodos().isEmpty() && i.verHistorial().isEmpty(), "Deshacer registro");
        c.agregarEstudiante("L00434012", "Perez", "Luis", "luis@espe.edu.ec", n("14"), n("14"), n("14"));
        c.agregarEstudiante("L00434013", "Ruiz", "Eva", "eva@espe.edu.ec", n("5"), n("10"), n("15"));
        verificar(c.listarNoAprobados().size() == 1 && c.listarNoAprobados().get(0).getId().equals("L00434013"), "Reporte mixto: solo no aprobados");
        System.out.println("Command y State: transiciones, historial, deshacer y reporte correctos.");
    }
}

package U2T2.presentacion;

import U2T2.logica.ControlEstudiante;
import U2T2.logica.command.*;
import java.math.BigDecimal;
import java.util.Scanner;

/** Interfaz alternativa por consola, con las mismas validaciones y comandos. */
public class MenuConsolaEstudiantes {
    private static final Scanner ENTRADA = new Scanner(System.in);
    public static void main(String[] args) {
        ControlEstudiante control = new ControlEstudiante();
        InvocadorComandos invocador = new InvocadorComandos();
        while (true) {
            System.out.println("\nCRUD · Command y State\n1 Registrar | 2 Listar | 3 Actualizar | 4 Eliminar | 5 Buscar | 6 No aprobados | 7 Deshacer | 8 Historial | 0 Salir");
            String opcion = leer("Opción: ");
            if (opcion.equals("0")) return;
            try {
                switch (opcion) {
                    case "1":
                    case "3":
                        String id = leer("ID (L y 8 dígitos): ");
                        String apellidos = leer("Apellidos: "), nombres = leer("Nombres: ");
                        String email = leer("Email (@espe.edu.ec): ");
                        BigDecimal p1 = nota("P1: "), p2 = nota("P2: "), p3 = nota("P3: ");
                        ComandoEstudiante comando = opcion.equals("1")
                                ? new RegistrarEstudianteComando(control, id, apellidos, nombres, email, p1, p2, p3)
                                : new ActualizarEstudianteComando(control, id, apellidos, nombres, email, p1, p2, p3);
                        System.out.println(invocador.ejecutar(comando));
                        break;
                    case "2": control.listarTodos().forEach(System.out::println); break;
                    case "4": System.out.println(invocador.ejecutar(new EliminarEstudianteComando(control, leer("ID a eliminar: ")))); break;
                    case "5": control.buscarEstudiantes(leer("ID, apellidos, nombres o email: ")).forEach(System.out::println); break;
                    case "6":
                        System.out.println("Reporte de no aprobados: " + control.listarNoAprobados().size());
                        control.listarNoAprobados().forEach(System.out::println);
                        break;
                    case "7": System.out.println(invocador.deshacerUltimo()); break;
                    case "8": invocador.verHistorial().forEach(System.out::println); break;
                    default: System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException ex) { System.out.println("Error: " + ex.getMessage()); }
        }
    }
    private static String leer(String mensaje) {
        System.out.print(mensaje);
        return ENTRADA.nextLine();
    }
    private static BigDecimal nota(String mensaje) {
        String texto = leer(mensaje).trim();
        if (!texto.matches("[0-9]+(?:[.,][0-9]+)?"))
            throw new IllegalArgumentException("Ingrese una nota decimal entre 0 y 20.");
        return new BigDecimal(texto.replace(',', '.'));
    }
}

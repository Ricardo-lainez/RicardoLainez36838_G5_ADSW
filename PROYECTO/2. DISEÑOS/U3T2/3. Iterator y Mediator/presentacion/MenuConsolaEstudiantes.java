package U2TI1.presentacion;

import U2TI1.logica.ControlEstudiante;
import U2TI1.logica.iterator.IteradorEstudiante;
import U2TI1.logica.mediator.ColegaAuditoria;
import U2TI1.logica.mediator.MediadorEstudiante;
import U2TI1.modelo.Estudiante;
import U2TI1.pdf.GeneradorReportePDF;

import java.io.File;
import java.util.Scanner;

/**
 * CAPA: Presentacion
 * Menu interactivo por consola. Solo captura datos y muestra resultados;
 * las reglas y los patrones viven en la capa de logica.
 */
public class MenuConsolaEstudiantes {

    private static final Scanner entrada = new Scanner(System.in);

    public static void main(String[] args) {
        // Mediator: se crea el mediador y los colegas que recibiran los avisos.
        MediadorEstudiante mediador = new MediadorEstudiante();
        ControlEstudiante control = new ControlEstudiante(mediador);
        ColegaAuditoria auditoria = new ColegaAuditoria(mediador);
        new U2TI1.logica.mediator.ColegaNotificacion(mediador);

        int opcion;
        do {
            System.out.println("\n===== CRUD ESTUDIANTES (Iterator + Mediator) =====");
            System.out.println("1. Registrar estudiante");
            System.out.println("2. Listar todos (recorrido con Iterator)");
            System.out.println("3. Listar aprobados (Iterator filtrado)");
            System.out.println("4. Listar reprobados (Iterator filtrado)");
            System.out.println("5. Actualizar estudiante");
            System.out.println("6. Eliminar estudiante");
            System.out.println("7. Buscar por ID");
            System.out.println("8. Generar reporte PDF");
            System.out.println("9. Ver bitacora (Mediator)");
            System.out.println("0. Salir");
            opcion = leerEntero("Opcion: ");

            switch (opcion) {
                case 1:
                    String id = leerTexto("ID: ");
                    String apellidos = leerTexto("Apellidos: ");
                    String nombres = leerTexto("Nombres: ");
                    String email = leerTexto("Email: ");
                    double p1 = leerDecimal("Nota P1 (0-20): ");
                    double p2 = leerDecimal("Nota P2 (0-20): ");
                    double p3 = leerDecimal("Nota P3 (0-20): ");
                    System.out.println(control.agregarEstudiante(id, apellidos, nombres, email, p1, p2, p3));
                    break;
                case 2:
                    listar(control, 0);
                    break;
                case 3:
                    listar(control, 1);
                    break;
                case 4:
                    listar(control, 2);
                    break;
                case 5:
                    String idAct = leerTexto("ID a actualizar: ");
                    String apAct = leerTexto("Nuevos apellidos: ");
                    String nomAct = leerTexto("Nuevos nombres: ");
                    String mailAct = leerTexto("Nuevo email: ");
                    double n1 = leerDecimal("Nueva nota P1: ");
                    double n2 = leerDecimal("Nueva nota P2: ");
                    double n3 = leerDecimal("Nueva nota P3: ");
                    System.out.println(control.actualizarEstudiante(idAct, apAct, nomAct, mailAct, n1, n2, n3));
                    break;
                case 6:
                    System.out.println(control.eliminarEstudiante(leerTexto("ID a eliminar: ")));
                    break;
                case 7:
                    Estudiante e = control.buscarPorId(leerTexto("ID a buscar: "));
                    System.out.println(e == null ? "No existe ese ID." : e);
                    break;
                case 8:
                    generarPdf(control);
                    break;
                case 9:
                    if (auditoria.getBitacora().isEmpty()) {
                        System.out.println("La bitacora esta vacia.");
                    } else {
                        auditoria.getBitacora().forEach(l -> System.out.println("   " + l));
                    }
                    break;
                case 0:
                    System.out.println("Fin del programa.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private static void listar(ControlEstudiante control, int filtro) {
        // Iterator: no se accede a la lista interna, solo se recorre con el iterador.
        // filtro 0 = todos, 1 = aprobados, 2 = reprobados.
        IteradorEstudiante it = filtro == 1 ? control.crearIteradorAprobados()
                : filtro == 2 ? control.crearIteradorReprobados()
                : control.crearIterador();
        int i = 1;
        boolean vacio = true;
        while (it.haySiguiente()) {
            System.out.println(i++ + ". " + it.siguiente());
            vacio = false;
        }
        if (vacio) {
            System.out.println("Sin resultados.");
        }
    }

    private static void generarPdf(ControlEstudiante control) {
        try {
            File destino = new File("reporte_estudiantes.pdf");
            GeneradorReportePDF.generar(destino, control.listarTodos());
            System.out.println("Reporte generado en: " + destino.getAbsolutePath());
        } catch (Exception ex) {
            System.out.println("Error al generar el PDF: " + ex.getMessage());
        }
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = entrada.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero.");
            }
        }
    }

    private static double leerDecimal(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = entrada.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(linea);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero decimal.");
            }
        }
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine();
    }
}

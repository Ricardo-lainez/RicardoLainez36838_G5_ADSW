package U2T2.presentacion;

import U2T2.logica.ControlEstudiante;
import U2T2.modelo.Estudiante;
import java.math.BigDecimal;

/** Pruebas ejecutables sin dependencias: fallan con AssertionError ante una regresión. */
public class PruebaCrudEstudiantes {
    private static int verificaciones;
    static BigDecimal n(String valor) { return new BigDecimal(valor); }
    static void verificar(boolean cumple, String mensaje) {
        verificaciones++;
        if (!cumple) throw new AssertionError(mensaje);
    }
    static boolean error(String resultado) { return resultado.startsWith("Error:"); }
    public static void main(String[] args) {
        ControlEstudiante c = new ControlEstudiante();
        verificar(c.listarNoAprobados().isEmpty(), "Reporte inicial vacío");
        verificar(!error(c.agregarEstudiante(" l00434011 ", " Torres ", " Ana ", " ANA@ESPE.EDU.EC ", n("0"), n("20"), n("20"))), "Registro y normalización");
        Estudiante ana = c.obtenerCopia("L00434011");
        verificar(ana.getApellidos().equals("Torres") && ana.getNombres().equals("Ana"), "Recortar nombres");
        verificar(ana.getEmail().equals("ana@espe.edu.ec"), "Normalizar email");
        verificar(ana.getPromedio().toPlainString().equals("13.33"), "Promedio con dos decimales");
        verificar(ana.getResultado().equals("No aprobado"), "Resultado inicial");
        verificar(error(c.agregarEstudiante("L00434011", "Perez", "Luis", "luis@espe.edu.ec", n("14"), n("14"), n("14"))), "ID duplicado");
        for (String id : new String[]{"", "12345", "L1234567", "L123456789", "A12345678", "L1234ABCD"})
            verificar(error(c.agregarEstudiante(id, "Perez", "Luis", "luis@espe.edu.ec", n("14"), n("14"), n("14"))), "ID inválido: " + id);
        for (String email : new String[]{"", "a@gmail.com", "a@espe.edu.ec.evil", "a@@espe.edu.ec", ".a@espe.edu.ec", "a..b@espe.edu.ec", "a b@espe.edu.ec", "a.@espe.edu.ec"})
            verificar(error(c.actualizarEstudiante(ana.getId(), "Torres", "Ana", email, n("14"), n("14"), n("14"))), "Email inválido: " + email);
        verificar(error(c.actualizarEstudiante(ana.getId(), " ", "Ana", ana.getEmail(), n("14"), n("14"), n("14"))), "Apellidos obligatorios");
        verificar(error(c.actualizarEstudiante(ana.getId(), "Torres", null, ana.getEmail(), n("14"), n("14"), n("14"))), "Nombres obligatorios");
        for (int parcial = 0; parcial < 3; parcial++) {
            for (BigDecimal invalida : new BigDecimal[]{null, n("-0.01"), n("20.01")}) {
                BigDecimal[] notas = {n("14"), n("14"), n("14")};
                notas[parcial] = invalida;
                verificar(error(c.actualizarEstudiante(ana.getId(), "Torres", "Ana", ana.getEmail(), notas[0], notas[1], notas[2])), "Nota inválida P" + (parcial + 1));
            }
        }
        verificar(c.obtenerCopia(ana.getId()).equals(ana), "Los errores no modifican el registro");
        verificar(error(c.actualizarEstudiante("L99999999", "X", "Y", "x@espe.edu.ec", n("14"), n("14"), n("14"))), "Actualizar inexistente");
        verificar(!error(c.actualizarEstudiante(ana.getId(), "Torres", "Ana", ana.getEmail(), n("14"), n("14"), n("14"))), "Actualizar válido");
        verificar(c.obtenerCopia(ana.getId()).estaAprobado(), "14 aprueba");
        verificar(c.listarNoAprobados().isEmpty(), "El reporte excluye aprobados");
        c.actualizarEstudiante(ana.getId(), "Torres", "Ana", ana.getEmail(), n("13.99"), n("13.99"), n("13.99"));
        verificar(c.listarNoAprobados().size() == 1, "13.99 no aprueba");
        c.actualizarEstudiante(ana.getId(), "Torres", "Ana", ana.getEmail(), n("13.995"), n("13.995"), n("13.995"));
        verificar(c.obtenerCopia(ana.getId()).getPromedio().toPlainString().equals("14.00") && c.obtenerCopia(ana.getId()).estaAprobado(), "Resultado sobre el promedio redondeado");
        c.obtenerCopia(ana.getId()).actualizarDatos("Otro", "Nombre", "otro@espe.edu.ec", n("0"), n("0"), n("0"));
        verificar(c.obtenerCopia(ana.getId()).getApellidos().equals("Torres"), "Aislamiento de copias");
        verificar(c.buscarEstudiantes("torres").size() == 1 && c.buscarEstudiantes("L004").size() == 1, "Búsqueda directa");
        verificar(!error(c.eliminarEstudiante(ana.getId())) && c.listarTodos().isEmpty(), "Eliminar");
        verificar(error(c.eliminarEstudiante(ana.getId())), "Eliminar inexistente");
        System.out.println("CRUD: " + verificaciones + " verificaciones correctas.");
    }
}

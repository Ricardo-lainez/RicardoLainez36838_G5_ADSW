package U2TI1.logica;

import U2TI1.datos.RepositorioEstudiante;
import U2TI1.logica.iterator.AgregadoEstudiante;
import U2TI1.logica.iterator.IteradorAprobados;
import U2TI1.logica.iterator.IteradorConcreto;
import U2TI1.logica.iterator.IteradorEstudiante;
import U2TI1.logica.iterator.IteradorReprobados;
import U2TI1.logica.mediator.Colega;
import U2TI1.logica.mediator.Mediador;
import U2TI1.modelo.Estudiante;

import java.util.List;

/**
 * CAPA: Logica de negocio
 * Responsabilidad: validar los datos y coordinar el CRUD de estudiantes.
 *
 * Iterator: es el AgregadoEstudiante; entrega iteradores para recorrer la
 *           coleccion (todos o solo aprobados) sin exponerla.
 * Mediator: es un Colega; cuando el CRUD cambia, envia un mensaje al mediador
 *           y el mediador avisa a los demas colegas (auditoria, notificacion, vista).
 */
public class ControlEstudiante extends Colega implements AgregadoEstudiante {

    /** Formato valido del ID institucional de la ESPE: L mayuscula + 8 digitos (ej. L00434011). */
    public static final String REGEX_ID = "L\\d{8}";

    /** Formato valido de email: usuario@dominio (acepta espe.edu.ec, gmail.com, hotmail.com, etc.). */
    public static final String REGEX_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final RepositorioEstudiante repo = new RepositorioEstudiante();

    public ControlEstudiante(Mediador mediador) {
        super(mediador);
    }

    // ---------- Mediator ----------
    @Override
    public String getNombre() { return "Control"; }

    @Override
    public void recibir(String tipo, Estudiante estudiante, String mensaje) {
        // El control origina los mensajes; no necesita reaccionar a los que el mismo envia.
    }

    // ---------- CRUD ----------

    /** RF: registrar un estudiante. Devuelve mensaje de exito o de error. */
    public String agregarEstudiante(String id, String apellidos, String nombres, String email,
                                    double notaP1, double notaP2, double notaP3) {
        String idNorm = normalizarId(id);
        String error = validarTodo(idNorm, apellidos, nombres, email, notaP1, notaP2, notaP3);
        if (error != null) {
            return error;
        }
        if (repo.existeId(idNorm)) {
            return "Error: Ya existe un estudiante con el ID " + idNorm + " (el ID es unico).";
        }

        Estudiante estudiante = new Estudiante(idNorm, apellidos.trim(), nombres.trim(),
                email.trim(), notaP1, notaP2, notaP3);
        repo.guardar(estudiante);
        String mensaje = "Se registro " + estudiante.getNombreCompleto() + " (ID " + idNorm + ")";
        enviar("REGISTRADO", estudiante.copiar(), mensaje);  // el mediador avisa a los colegas
        return "Agregado exitosamente: " + estudiante.getNombreCompleto();
    }

    /** Actualiza los datos de un estudiante existente. El ID no cambia. */
    public String actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                       double notaP1, double notaP2, double notaP3) {
        String idNorm = normalizarId(id);
        if (idNorm.isEmpty()) {
            return "Error: El ID es obligatorio.";
        }
        if (!repo.existeId(idNorm)) {
            return "Error: No existe un estudiante con el ID " + idNorm + ".";
        }
        String error = validarTodo(idNorm, apellidos, nombres, email, notaP1, notaP2, notaP3);
        if (error != null) {
            return error;
        }

        Estudiante actualizado = new Estudiante(idNorm, apellidos.trim(), nombres.trim(),
                email.trim(), notaP1, notaP2, notaP3);
        repo.actualizar(actualizado);
        String mensaje = "Se actualizo " + actualizado.getNombreCompleto() + " (ID " + idNorm + ")";
        enviar("ACTUALIZADO", actualizado.copiar(), mensaje);
        return "Actualizado exitosamente: " + actualizado.getNombreCompleto();
    }

    /** Elimina un estudiante por su ID. */
    public String eliminarEstudiante(String id) {
        String idNorm = normalizarId(id);
        if (idNorm.isEmpty()) {
            return "Error: El ID es obligatorio.";
        }
        Estudiante existente = repo.buscarPorId(idNorm);
        if (existente == null) {
            return "Error: No existe un estudiante con el ID " + idNorm + ".";
        }

        repo.eliminar(idNorm);
        String mensaje = "Se elimino " + existente.getNombreCompleto() + " (ID " + idNorm + ")";
        enviar("ELIMINADO", existente.copiar(), mensaje);
        return "Eliminado exitosamente: " + existente.getNombreCompleto();
    }

    public List<Estudiante> listarTodos() {
        return repo.listarTodos();
    }

    public Estudiante buscarPorId(String id) {
        return repo.buscarPorId(normalizarId(id));
    }

    public int contar() {
        return repo.contar();
    }

    // ---------- Iterator (AgregadoEstudiante) ----------
    @Override
    public IteradorEstudiante crearIterador() {
        // Se entrega una copia de la lista: el cliente recorre con el iterador,
        // nunca toca la coleccion interna del repositorio.
        return new IteradorConcreto(repo.listarTodos());
    }

    @Override
    public IteradorEstudiante crearIteradorAprobados() {
        return new IteradorAprobados(repo.listarTodos());
    }

    @Override
    public IteradorEstudiante crearIteradorReprobados() {
        return new IteradorReprobados(repo.listarTodos());
    }

    // ---------- Validaciones ----------
    public String normalizarId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    /** El ID sigue el formato institucional de la ESPE: L mayuscula seguida de 8 digitos. */
    public boolean validarId(String id) {
        return id != null && id.trim().toUpperCase().matches(REGEX_ID);
    }

    public boolean validarTextoRequerido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public boolean validarEmail(String email) {
        return email != null && email.trim().matches(REGEX_EMAIL);
    }

    public boolean validarNota(double nota) {
        return !Double.isNaN(nota) && nota >= Estudiante.NOTA_MINIMA && nota <= Estudiante.NOTA_MAXIMA;
    }

    /**
     * Valida todos los campos. Devuelve null si todo esta bien, o un mensaje
     * de error explicando el primer problema encontrado.
     */
    public String validarTodo(String id, String apellidos, String nombres, String email,
                              double notaP1, double notaP2, double notaP3) {
        if (!validarId(id)) {
            return "Error: El ID es obligatorio y debe tener el formato ESPE: L seguido de 8 digitos (ej. L00434011).";
        }
        if (!validarTextoRequerido(apellidos)) {
            return "Error: Los apellidos son obligatorios.";
        }
        if (!validarTextoRequerido(nombres)) {
            return "Error: Los nombres son obligatorios.";
        }
        if (!validarEmail(email)) {
            return "Error: El email es obligatorio y debe tener formato usuario@dominio (ej. usuario@espe.edu.ec o usuario@gmail.com).";
        }
        if (!validarNota(notaP1) || !validarNota(notaP2) || !validarNota(notaP3)) {
            return "Error: Las notas P1, P2 y P3 son obligatorias y deben estar entre 0 y 20.";
        }
        return null;
    }
}

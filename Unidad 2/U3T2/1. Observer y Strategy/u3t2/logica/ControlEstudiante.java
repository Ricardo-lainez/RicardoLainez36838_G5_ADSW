package u3t2.logica;

import u3t2.datos.RepositorioEstudiante;
import u3t2.logica.observer.EventoEstudiante;
import u3t2.logica.observer.ObservadorEstudiante;
import u3t2.logica.observer.SujetoEventosEstudiante;
import u3t2.logica.observer.TipoEventoEstudiante;
import u3t2.logica.strategy.BusquedaPorIdStrategy;
import u3t2.logica.strategy.EstrategiaBusquedaEstudiante;
import u3t2.logica.strategy.EstrategiaReporte;
import u3t2.logica.strategy.Reporte;
import u3t2.logica.strategy.ReporteAprobadosStrategy;
import u3t2.modelo.Estudiante;
import u3t2.modelo.Resultado;
import java.util.ArrayList;
import java.util.List;

/**
 * CAPA: Logica de negocio
 * Valida los datos y coordina el CRUD.
 * Observer: es el sujeto, avisa a los observadores cada vez que el CRUD cambia.
 * Strategy: es el contexto de dos familias de estrategias, la busqueda (por ID o por apellido)
 * y el reporte (aprobados o no aprobados). Usa la que tenga asignada en cada una.
 */
public class ControlEstudiante implements SujetoEventosEstudiante {
    // solo correos institucionales: usuario@espe.edu.ec
    private static final String FORMATO_EMAIL = "^[a-z0-9._%+-]+@espe\\.edu\\.ec$";

    private final RepositorioEstudiante repo = new RepositorioEstudiante();
    private final List<ObservadorEstudiante> observadores = new ArrayList<>();  // los suscritos
    // Strategy: la estrategia actual, al inicio el reporte de aprobados
    private EstrategiaReporte estrategiaReporte = new ReporteAprobadosStrategy();
    // Strategy: la busqueda actual, al inicio por ID
    private EstrategiaBusquedaEstudiante estrategiaBusqueda = new BusquedaPorIdStrategy();

    // ---------- Observer ----------
    @Override
    public void agregarObservador(ObservadorEstudiante observador) {
        if (!observadores.contains(observador)) observadores.add(observador);
    }

    @Override
    public void quitarObservador(ObservadorEstudiante observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores(EventoEstudiante evento) {
        // recorre a los suscritos y les pasa el mismo aviso
        for (ObservadorEstudiante observador : new ArrayList<>(observadores)) {
            observador.actualizar(evento);
        }
    }

    // ---------- CRUD ----------
    // RF-01: Registrar estudiante
    public Resultado registrar(String idIngresado, String apellidos, String nombres, String email,
                               double p1, double p2, double p3) {
        String id = normalizarId(idIngresado);
        if (!validarId(id)) {
            return Resultado.error("ID invalido. Use el formato ESPE: L y 8 digitos (ej. L00434011).");
        }
        if (repo.existeId(id)) {
            return Resultado.error("Ya existe un estudiante con el ID " + id + ". El ID debe ser unico.");
        }
        String problema = validarDatos(apellidos, nombres, email, p1, p2, p3);
        if (problema != null) return Resultado.error(problema);

        Estudiante e = new Estudiante(id, limpiar(apellidos), limpiar(nombres), email.trim().toLowerCase(), p1, p2, p3);
        repo.guardar(e);  // primero se guarda y despues se avisa
        notificarObservadores(new EventoEstudiante(TipoEventoEstudiante.REGISTRADO, e.copiar(),
                "Se registro a " + e.getNombreCompleto() + " con promedio " + formato(e.getPromedio()) + " (" + e.getResultado() + ")"));
        return Resultado.ok("Registrado: " + e.getNombreCompleto() + ", promedio " + formato(e.getPromedio())
                + ", " + e.getResultado() + ".");
    }

    // RF-04: Listar estudiantes
    public List<Estudiante> listarTodos() {
        return repo.listarTodos();
    }

    public Estudiante buscarPorId(String id) {
        Estudiante e = repo.buscarPorId(normalizarId(id));
        return e == null ? null : e.copiar();
    }

    // RF-02: Actualizar estudiante (el ID no se cambia, solo identifica a quien)
    public Resultado actualizar(String idIngresado, String apellidos, String nombres, String email,
                                double p1, double p2, double p3) {
        String id = normalizarId(idIngresado);
        if (repo.buscarPorId(id) == null) {
            return Resultado.error("No existe un estudiante con el ID " + id + ".");
        }
        String problema = validarDatos(apellidos, nombres, email, p1, p2, p3);
        if (problema != null) return Resultado.error(problema);

        Estudiante datos = new Estudiante(id, limpiar(apellidos), limpiar(nombres), email.trim().toLowerCase(), p1, p2, p3);
        repo.actualizar(datos);
        notificarObservadores(new EventoEstudiante(TipoEventoEstudiante.ACTUALIZADO, datos.copiar(),
                "Se actualizo a " + datos.getNombreCompleto() + ", nuevo promedio " + formato(datos.getPromedio())
                        + " (" + datos.getResultado() + ")"));
        return Resultado.ok("Actualizado: ID " + id + ", promedio " + formato(datos.getPromedio()) + ", " + datos.getResultado() + ".");
    }

    // RF-03: Eliminar estudiante
    public Resultado eliminar(String idIngresado) {
        String id = normalizarId(idIngresado);
        Estudiante e = repo.buscarPorId(id);
        if (e == null) {
            return Resultado.error("No existe un estudiante con el ID " + id + ".");
        }
        Estudiante copia = e.copiar();  // copia antes de borrar, para el aviso
        repo.eliminar(id);
        notificarObservadores(new EventoEstudiante(TipoEventoEstudiante.ELIMINADO, copia,
                "Se elimino a " + copia.getNombreCompleto() + " (ID " + id + ")"));
        return Resultado.ok("Eliminado: " + copia.getNombreCompleto() + " (ID " + id + ").");
    }

    // ---------- Validaciones (RF-05) ----------
    /** Devuelve null si todo esta bien, o el mensaje del primer problema que encuentra. */
    public String validarDatos(String apellidos, String nombres, String email, double p1, double p2, double p3) {
        if (apellidos == null || apellidos.trim().isEmpty()) return "Los apellidos son obligatorios.";
        if (nombres == null || nombres.trim().isEmpty()) return "Los nombres son obligatorios.";
        if (!validarEmail(email)) return "Email invalido. Debe ser institucional: usuario@espe.edu.ec (ej. ana.perez@espe.edu.ec).";
        if (!validarNota(p1)) return "La nota P1 debe estar entre 0 y 20.";
        if (!validarNota(p2)) return "La nota P2 debe estar entre 0 y 20.";
        if (!validarNota(p3)) return "La nota P3 debe estar entre 0 y 20.";
        return null;
    }

    public boolean validarEmail(String email) {
        return email != null && email.trim().toLowerCase().matches(FORMATO_EMAIL);
    }

    public boolean validarNota(double nota) {
        return nota >= Estudiante.NOTA_MINIMA && nota <= Estudiante.NOTA_MAXIMA;
    }

    /** El ID ESPE es una L mayuscula y 8 digitos. */
    public boolean validarId(String id) {
        return id != null && id.matches("L\\d{8}");
    }

    /** Quita espacios y pasa a mayuscula: "l00434011" queda "L00434011". */
    public String normalizarId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    private static String limpiar(String texto) {
        return texto.trim().replaceAll("\\s+", " ");  // quita espacios repetidos
    }

    private static String formato(double valor) {
        return String.format("%.2f", valor);
    }

    // ---------- Strategy: busqueda ----------
    // RF-06: Buscar estudiantes por ID o por apellido
    public void cambiarEstrategiaBusqueda(EstrategiaBusquedaEstudiante estrategia) {
        this.estrategiaBusqueda = estrategia;  // se cambia el algoritmo de busqueda en tiempo de ejecucion
    }

    public String getNombreBusqueda() {
        return estrategiaBusqueda.getNombre();
    }

    public List<Estudiante> buscarEstudiantes(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return repo.listarTodos();
        }
        // el control no sabe si busca por ID o por apellido, solo llama a buscar()
        return estrategiaBusqueda.buscar(repo.listarTodos(), criterio);
    }

    // ---------- Strategy: reporte ----------
    // RF-07: Generar reporte con la estrategia elegida
    public void cambiarEstrategiaReporte(EstrategiaReporte estrategia) {
        this.estrategiaReporte = estrategia;  // aqui se cambia el algoritmo mientras el programa corre
    }

    public String getNombreEstrategia() {
        return estrategiaReporte.getNombre();
    }

    public String getClaseEstrategia() {
        return estrategiaReporte.getClass().getSimpleName();
    }

    public Reporte generarReporte() {
        List<Estudiante> todos = repo.listarTodos();
        // el control no sabe que estrategia tiene, solo le pide seleccionar()
        List<Estudiante> seleccion = estrategiaReporte.seleccionar(todos);
        return new Reporte(estrategiaReporte.getTitulo(), getClaseEstrategia(), seleccion, todos.size());
    }
}

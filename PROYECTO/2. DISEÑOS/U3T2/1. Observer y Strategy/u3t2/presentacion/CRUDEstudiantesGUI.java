package u3t2.presentacion;

import u3t2.logica.ControlEstudiante;
import u3t2.logica.observer.EventoEstudiante;
import u3t2.logica.observer.ObservadorAuditoriaEstudiante;
import u3t2.logica.observer.ObservadorEstadisticasEstudiante;
import u3t2.logica.observer.ObservadorEstudiante;
import u3t2.logica.observer.ObservadorNotificacionEstudiante;
import u3t2.logica.strategy.BusquedaPorApellidoStrategy;
import u3t2.logica.strategy.BusquedaPorIdStrategy;
import u3t2.logica.strategy.EstrategiaBusquedaEstudiante;
import u3t2.logica.strategy.EstrategiaReporte;
import u3t2.logica.strategy.Reporte;
import u3t2.logica.strategy.ReporteAprobadosStrategy;
import u3t2.logica.strategy.ReporteNoAprobadosStrategy;
import u3t2.modelo.Estudiante;
import u3t2.modelo.Resultado;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CAPA: Presentacion
 * CRUD de estudiantes con notas, promedio y resultado, y dos patrones:
 * - Observer: cada cambio del CRUD se avisa a cuatro observadores (auditoria, notificacion,
 *   estadisticas y la vista). Se ve en vivo quien recibio el aviso.
 * - Strategy: la busqueda usa la estrategia elegida (por ID o por apellido) y el reporte
 *   se arma con la estrategia elegida (aprobados o no aprobados).
 * La traza de patrones dice, paso a paso, que patron intervino en cada accion.
 */
public class CRUDEstudiantesGUI extends JFrame {

    // ---------------- Paleta ----------------
    private static final Color FONDO = new Color(0xF2F4F8);
    private static final Color TARJETA = Color.WHITE;
    private static final Color BORDE = new Color(0xE2E6EE);
    private static final Color TEXTO = new Color(0x18202F);
    private static final Color TEXTO_SUAVE = new Color(0x6A7386);
    private static final Color CAMPO = new Color(0xF7F8FB);
    private static final Color EXITO = new Color(0x159A5B);
    private static final Color ERROR = new Color(0xD8434B);
    private static final Color C_CRUD = new Color(0x4054D6);      // acciones del CRUD
    private static final Color C_OBSERVER = new Color(0x0F9F7A);  // un color por patron
    private static final Color C_STRATEGY = new Color(0xE08A00);
    private static final Color C_SISTEMA = new Color(0x6A7386);

    private static final String FAMILIA = elegirFuente();
    private static final Font F_NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    private static final Font F_NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    private static final Font F_PEQUENA = new Font(FAMILIA, Font.PLAIN, 11);
    private static final Font F_TITULO = new Font(FAMILIA, Font.BOLD, 15);
    private static final Font F_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);
    private static final Font F_TABLA = new Font(FAMILIA, Font.PLAIN, 12);
    private static final Font F_NEGRITA_12 = new Font(FAMILIA, Font.BOLD, 12);

    // ---------------- Logica ----------------
    private final ControlEstudiante control = new ControlEstudiante();
    private final ObservadorAuditoriaEstudiante auditoria = new ObservadorAuditoriaEstudiante();
    private final ObservadorNotificacionEstudiante notificacion = new ObservadorNotificacionEstudiante();
    private final ObservadorEstadisticasEstudiante estadisticas = new ObservadorEstadisticasEstudiante();
    private final String[] clasesEstrategia = {"ReporteAprobadosStrategy", "ReporteNoAprobadosStrategy"};
    private int estrategiaActual = 0;
    private final String[] clasesBusqueda = {"BusquedaPorIdStrategy", "BusquedaPorApellidoStrategy"};
    private int busquedaActual = 0;

    // ---------------- Formulario y tabla ----------------
    private final JTextField txtId = campo("Ej. L00434011");
    private final JTextField txtApellidos = campo("Apellidos");
    private final JTextField txtNombres = campo("Nombres");
    private final JTextField txtEmail = campo("usuario@espe.edu.ec");
    private final JTextField txtP1 = campo("0 a 20");
    private final JTextField txtP2 = campo("0 a 20");
    private final JTextField txtP3 = campo("0 a 20");
    private final JLabel lblPromedioForm = valor("-");
    private final JLabel lblResultadoForm = valor("-");
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID ESPE", "Apellidos", "Nombres", "Email", "P1", "P2", "P3", "Prom.", "Resultado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JLabel lblEstado = new JLabel("Listo. Registre un estudiante con su ID ESPE y sus tres notas.");
    private final JLabel lblContador = new JLabel("0 estudiantes");
    private final JButton[] botonesEstrategia = new JButton[2];
    private final JButton[] botonesBusqueda = new JButton[2];
    private final JTextField txtBuscar = campo("ID o apellido a buscar");
    private final JLabel lblBusquedaActiva = valor(clasesBusqueda[0]);
    private final JLabel lblUltimaBusqueda = valor("Sin busquedas");

    // ---------------- Panel de patrones ----------------
    private final TarjetaPatron tarjetaObserver = new TarjetaPatron("OBSERVER", "Los cambios se avisan a los suscritos", C_OBSERVER);
    private final TarjetaPatron tarjetaStrategy = new TarjetaPatron("STRATEGY", "Busqueda y reporte cambian de algoritmo", C_STRATEGY);
    private final JLabel lblEvento = valor("Sin eventos");
    private final Chip chipAuditoria = new Chip("Auditoria");
    private final Chip chipNotificacion = new Chip("Notificacion");
    private final Chip chipEstadisticas = new Chip("Estadisticas");
    private final Chip chipVista = new Chip("Vista");
    private final JLabel lblAprobados = valor("0");
    private final JLabel lblNoAprobados = valor("0");
    private final JLabel lblPromGeneral = valor("0.00");
    private final JLabel lblEstrategia = valor(clasesEstrategia[0]);
    private final JLabel lblUltimoReporte = valor("Sin reportes");
    private final DefaultListModel<Traza> modeloTraza = new DefaultListModel<>();
    private final JList<Traza> listaTraza = new JList<>(modeloTraza);

    // ---------------- Pestanas ----------------
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private final List<JButton> botonesPestana = new ArrayList<>();
    // Observer: cada suscriptor envuelto, para poder quitarlo y volverlo a poner
    private ObservadorEstudiante obsAuditoria;
    private ObservadorEstudiante obsNotificacion;
    private ObservadorEstudiante obsEstadisticas;
    private ObservadorEstudiante obsVista;
    private final DefaultListModel<String> recibidosAuditoria = new DefaultListModel<>();
    private final DefaultListModel<String> recibidosNotificacion = new DefaultListModel<>();
    private final DefaultListModel<String> recibidosEstadisticas = new DefaultListModel<>();
    private final DefaultListModel<String> recibidosVista = new DefaultListModel<>();
    private final JLabel lblAvisos = valor("0");
    // Strategy: las dos estrategias sobre la misma lista
    private final DefaultListModel<String> resAprobados = new DefaultListModel<>();
    private final DefaultListModel<String> resNoAprobados = new DefaultListModel<>();
    private final JTextField txtComparar = campo("Texto para las 2 busquedas");
    private final DefaultListModel<String> resPorId = new DefaultListModel<>();
    private final DefaultListModel<String> resPorApellido = new DefaultListModel<>();
    // Reportes
    private Reporte reporteActual;
    private final JLabel lblRepTitulo = new JLabel("Elija un reporte");
    private final JLabel lblRepInfo = new JLabel("Presione Reporte de aprobados o Reporte de no aprobados.");
    private final JLabel lblRepTotal = new JLabel("-");
    private final JLabel lblRepPromedio = new JLabel("-");
    private final JLabel lblRepAlto = new JLabel("-");
    private final JLabel lblRepBajo = new JLabel("-");
    private final DefaultTableModel modeloReporte = new DefaultTableModel(
            new Object[]{"#", "ID ESPE", "Apellidos y nombres", "Email", "P1", "P2", "P3", "Promedio"}, 0) {
        @Override
        public boolean isCellEditable(int f, int c) { return false; }
    };
    private final JTable tablaReporte = new JTable(modeloReporte);
    private Color colorReporte = C_STRATEGY;

    public CRUDEstudiantesGUI() {
        super("CRUD Estudiantes - Observer y Strategy");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1400, 880));

        // Observer: se suscriben cuatro observadores al control.
        // Cada uno se envuelve para que la traza muestre cuando recibe el aviso.
        obsAuditoria = conTraza(chipAuditoria, recibidosAuditoria, auditoria);
        obsNotificacion = conTraza(chipNotificacion, recibidosNotificacion, notificacion);
        obsEstadisticas = conTraza(chipEstadisticas, recibidosEstadisticas, estadisticas);
        obsVista = conTraza(chipVista, recibidosVista, this::alRecibirEvento);
        control.agregarObservador(obsAuditoria);
        control.agregarObservador(obsNotificacion);
        control.agregarObservador(obsEstadisticas);
        control.agregarObservador(obsVista);  // la ventana tambien es un observador

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        cuerpo.add(crearFormulario(), BorderLayout.WEST);
        cuerpo.add(crearCentro(), BorderLayout.CENTER);
        cuerpo.add(crearPanelPatrones(), BorderLayout.EAST);

        contenedor.setOpaque(false);
        contenedor.add(cuerpo, "CRUD");
        contenedor.add(crearPestanaObserver(), "OBSERVER");
        contenedor.add(crearPestanaStrategy(), "STRATEGY");
        contenedor.add(crearPestanaReportes(), "REPORTES");
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(crearBarraPestanas(), BorderLayout.NORTH);
        centro.add(contenedor, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(null);
        marcarEstrategia(0);
        marcarBusqueda(0);
        trazar(C_SISTEMA, "INICIO", "Se suscribieron 4 observadores: Auditoria, Notificacion, Estadisticas y Vista");
        iniciarAccion("Carga inicial de 5 estudiantes");
        DatosIniciales.cargar(control);  // cada registro dispara los avisos de Observer
        refrescarTabla();
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Se cargaron " + control.listarTodos().size() + " estudiantes. Puede registrar, editar, buscar o generar reportes.");
    }

    // ============================================================
    //  Acciones del CRUD
    // ============================================================

    private void registrar() {
        double[] notas = leerNotas();
        if (notas == null) return;
        iniciarAccion("Registrar");
        trazar(C_SISTEMA, "CRUD", "control.registrar(...) valida ID, datos, email y notas");
        Resultado r = control.registrar(txtId.getText(), txtApellidos.getText(), txtNombres.getText(),
                txtEmail.getText(), notas[0], notas[1], notas[2]);  // si sale bien, aqui se disparan los avisos
        terminarAccion(r);
        if (r.isExito()) limpiarFormulario();
    }

    private void actualizar() {
        if (txtId.getText().trim().isEmpty()) {
            mostrarResultado(Resultado.error("Seleccione un estudiante de la tabla para actualizarlo."));
            return;
        }
        double[] notas = leerNotas();
        if (notas == null) return;
        iniciarAccion("Actualizar");
        trazar(C_SISTEMA, "CRUD", "control.actualizar(...) recalcula promedio y resultado");
        Resultado r = control.actualizar(txtId.getText(), txtApellidos.getText(), txtNombres.getText(),
                txtEmail.getText(), notas[0], notas[1], notas[2]);
        terminarAccion(r);
    }

    private void eliminar() {
        if (txtId.getText().trim().isEmpty()) {
            mostrarResultado(Resultado.error("Seleccione un estudiante de la tabla para eliminarlo."));
            return;
        }
        iniciarAccion("Eliminar");
        trazar(C_SISTEMA, "CRUD", "control.eliminar(" + control.normalizarId(txtId.getText()) + ")");
        Resultado r = control.eliminar(txtId.getText());
        terminarAccion(r);
        if (r.isExito()) limpiarFormulario();
    }

    private void terminarAccion(Resultado r) {
        if (!r.isExito()) {
            trazar(ERROR, "VALIDA", "No paso la validacion: no se guarda y no se avisa a nadie");
        }
        mostrarResultado(r);
    }

    // ============================================================
    //  Strategy
    // ============================================================

    /** Crea la estrategia segun el indice: 0 aprobados, 1 no aprobados. */
    private EstrategiaReporte crearEstrategia(int indice) {
        return indice == 1 ? new ReporteNoAprobadosStrategy() : new ReporteAprobadosStrategy();
    }

    private void cambiarEstrategia(int indice) {
        cambiarEstrategia(indice, "Cambiar estrategia");
    }

    private void cambiarEstrategia(int indice, String accion) {
        iniciarAccion(accion);
        tarjetaStrategy.activar();
        control.cambiarEstrategiaReporte(crearEstrategia(indice));  // se cambia el algoritmo sin tocar el control
        marcarEstrategia(indice);
        trazar(C_STRATEGY, "STRATEGY", "cambiarEstrategiaReporte(new " + clasesEstrategia[indice] + "())");
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Estrategia de reporte: " + control.getNombreEstrategia());
    }

    /** Elige la estrategia y arma el reporte. La llamada a generarReporte() es la misma para los dos. */
    private void generarReporte(int indice) {
        cambiarEstrategia(indice, "Generar reporte");
        reporteActual = control.generarReporte();
        trazar(C_STRATEGY, "STRATEGY", "generarReporte(): el control llama a seleccionar() sin saber que estrategia es");
        trazar(C_STRATEGY, "STRATEGY", clasesEstrategia[indice] + ".seleccionar() devolvio "
                + reporteActual.getTotal() + " de " + reporteActual.getTotalRegistrados());
        lblUltimoReporte.setText(control.getNombreEstrategia() + ": " + reporteActual.getTotal() + " estudiante(s)");
        pintarReporte();
        mostrarPestana("REPORTES");
        lblEstado.setForeground(EXITO);
        lblEstado.setText(reporteActual.getTitulo() + ": " + reporteActual.getTotal() + " de "
                + reporteActual.getTotalRegistrados() + " estudiantes.");
    }

    private void exportarReporte() {
        if (reporteActual == null) {
            mostrarResultado(Resultado.error("Primero genere un reporte."));
            return;
        }
        String nombre = estrategiaActual == 0 ? "reporte_aprobados.txt" : "reporte_no_aprobados.txt";
        File archivo = new File(nombre);
        try {
            Files.write(archivo.toPath(), reporteActual.aTexto().getBytes(StandardCharsets.UTF_8));
            mostrarResultado(Resultado.ok("Reporte guardado en " + archivo.getAbsolutePath()));
        } catch (IOException ex) {
            mostrarResultado(Resultado.error("No se pudo guardar el reporte: " + ex.getMessage()));
        }
    }

    /** Crea la estrategia de busqueda: 0 por ID, 1 por apellido. */
    private EstrategiaBusquedaEstudiante crearBusqueda(int indice) {
        return indice == 1 ? new BusquedaPorApellidoStrategy() : new BusquedaPorIdStrategy();
    }

    private void cambiarBusqueda(int indice) {
        iniciarAccion("Cambiar busqueda");
        tarjetaStrategy.activar();
        control.cambiarEstrategiaBusqueda(crearBusqueda(indice));  // se cambia el algoritmo sin tocar el control
        marcarBusqueda(indice);
        trazar(C_STRATEGY, "STRATEGY", "cambiarEstrategiaBusqueda(new " + clasesBusqueda[indice] + "())");
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Estrategia de busqueda: " + control.getNombreBusqueda());
    }

    private void buscar() {
        String criterio = txtBuscar.getText().trim();
        if (criterio.isEmpty()) {
            refrescarTabla();
            return;
        }
        iniciarAccion("Buscar");
        tarjetaStrategy.activar();
        List<Estudiante> resultado = control.buscarEstudiantes(criterio);  // misma llamada para las 2 busquedas
        refrescarTabla(resultado);
        trazar(C_STRATEGY, "STRATEGY", "buscarEstudiantes('" + criterio + "'): el control no sabe que algoritmo usa");
        trazar(C_STRATEGY, "STRATEGY", clasesBusqueda[busquedaActual] + ".buscar() devolvio " + resultado.size() + " resultado(s)");
        lblUltimaBusqueda.setText("'" + criterio + "' -> " + resultado.size() + " resultado(s)");
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Busqueda " + control.getNombreBusqueda() + " '" + criterio + "': " + resultado.size() + " resultado(s).");
    }

    /** Strategy: el mismo texto pasa por las dos busquedas, cada una con su algoritmo. */
    private void compararBusquedas() {
        String texto = txtComparar.getText().trim();
        if (texto.isEmpty()) return;
        iniciarAccion("Comparar las 2 busquedas");
        tarjetaStrategy.activar();
        List<Estudiante> todos = control.listarTodos();
        List<DefaultListModel<String>> modelos = Arrays.asList(resPorId, resPorApellido);
        for (int i = 0; i < 2; i++) {
            List<Estudiante> r = crearBusqueda(i).buscar(todos, texto);  // misma llamada, distinto algoritmo
            modelos.get(i).clear();
            modelos.get(i).addElement(r.size() + " resultado(s) con '" + texto + "'");
            for (Estudiante e : r) modelos.get(i).addElement(e.getId() + "  " + e.getNombreCompleto());
            if (r.isEmpty()) modelos.get(i).addElement("(sin resultados)");
            trazar(C_STRATEGY, "STRATEGY", clasesBusqueda[i] + ".buscar('" + texto + "') -> " + r.size());
        }
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Se ejecutaron las 2 busquedas con '" + texto + "'.");
    }

    /** Strategy: la misma lista pasa por las dos estrategias, cada una con su algoritmo. */
    private void compararEstrategias() {
        iniciarAccion("Aplicar las 2 estrategias");
        tarjetaStrategy.activar();
        List<Estudiante> todos = control.listarTodos();
        List<DefaultListModel<String>> modelos = Arrays.asList(resAprobados, resNoAprobados);
        for (int i = 0; i < 2; i++) {
            List<Estudiante> r = crearEstrategia(i).seleccionar(todos);  // misma llamada, distinto algoritmo
            modelos.get(i).clear();
            modelos.get(i).addElement(r.size() + " de " + todos.size() + " estudiante(s)");
            for (Estudiante e : r) {
                modelos.get(i).addElement(String.format("%5.2f  %s  %s", e.getPromedio(), e.getId(), e.getNombreCompleto()));
            }
            if (r.isEmpty()) modelos.get(i).addElement("(nadie cumple esta estrategia)");
            trazar(C_STRATEGY, "STRATEGY", clasesEstrategia[i] + ".seleccionar(lista) -> " + r.size());
        }
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Se aplicaron las 2 estrategias a los " + todos.size() + " estudiantes.");
    }

    // ============================================================
    //  Observer en la vista
    // ============================================================

    /** Envuelve un observador para que su chip se encienda y la traza diga que recibio el aviso. */
    private ObservadorEstudiante conTraza(Chip chip, DefaultListModel<String> recibidos, ObservadorEstudiante real) {
        return evento -> {
            tarjetaObserver.activar();
            chip.encender();
            recibidos.add(0, evento.getTipo() + "  " + evento.getEstudiante().getNombreCompleto());
            lblAvisos.setText(String.valueOf(Integer.parseInt(lblAvisos.getText()) + 1));
            lblEvento.setText(evento.getTipo().name());
            trazar(C_OBSERVER, "OBSERVER", chip.nombre + ".actualizar(" + evento.getTipo() + ")");
            real.actualizar(evento);
            if (real == estadisticas) pintarEstadisticas();
        };
    }

    /** Lo que hace la vista cuando le llega un aviso: nadie le pide que se refresque. */
    private void alRecibirEvento(EventoEstudiante evento) {
        txtBuscar.setText("");  // al cambiar el CRUD se vuelve a mostrar la lista completa
        refrescarTabla();
        if (reporteActual != null) {  // si ya hay un reporte abierto, se vuelve a armar solo
            reporteActual = control.generarReporte();
            pintarReporte();
        }
    }

    private void pintarEstadisticas() {
        lblAprobados.setText(String.valueOf(estadisticas.getAprobados()));
        lblNoAprobados.setText(String.valueOf(estadisticas.getNoAprobados()));
        lblPromGeneral.setText(String.format("%.2f", estadisticas.getPromedioGeneral()));
    }

    // ============================================================
    //  Interfaz: encabezado, formulario, tabla y panel de patrones
    // ============================================================

    private JComponent crearEncabezado() {
        JPanel barra = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x12302B), getWidth(), 0, new Color(0x2B3A6B)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        barra.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Gestion de Estudiantes y Calificaciones");
        titulo.setFont(new Font(FAMILIA, Font.BOLD, 21));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("CRUD con ID ESPE, notas de 3 parciales y reportes. Patrones Observer y Strategy");
        sub.setFont(F_NORMAL);
        sub.setForeground(new Color(0xB8D9D0));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(sub);
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        leyenda.setOpaque(false);
        leyenda.add(pastilla("Observer", C_OBSERVER));
        leyenda.add(pastilla("Strategy", C_STRATEGY));
        barra.add(textos, BorderLayout.WEST);
        barra.add(leyenda, BorderLayout.EAST);
        return barra;
    }

    private JComponent crearFormulario() {
        Tarjeta t = new Tarjeta();
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setPreferredSize(new Dimension(285, 0));
        t.add(tituloSeccion("Datos del estudiante"));
        t.add(Box.createVerticalStrut(10));
        t.add(etiqueta("ID ESPE"));
        t.add(txtId);
        t.add(textoAyuda("L y 8 digitos. Unico, no se puede modificar."));
        t.add(Box.createVerticalStrut(8));
        t.add(etiqueta("Apellidos"));
        t.add(txtApellidos);
        t.add(Box.createVerticalStrut(8));
        t.add(etiqueta("Nombres"));
        t.add(txtNombres);
        t.add(Box.createVerticalStrut(8));
        t.add(etiqueta("Email"));
        t.add(txtEmail);
        t.add(textoAyuda("Solo correo institucional @espe.edu.ec"));
        t.add(Box.createVerticalStrut(8));
        t.add(etiqueta("Notas de los parciales (0 a 20)"));
        JPanel notas = new JPanel(new GridLayout(2, 3, 8, 2));
        notas.setOpaque(false);
        notas.setAlignmentX(Component.LEFT_ALIGNMENT);
        notas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        notas.add(textoAyuda("P1"));
        notas.add(textoAyuda("P2"));
        notas.add(textoAyuda("P3"));
        notas.add(txtP1);
        notas.add(txtP2);
        notas.add(txtP3);
        t.add(notas);
        t.add(Box.createVerticalStrut(10));

        // promedio y resultado: se calculan solos mientras se escriben las notas
        Tarjeta calc = new Tarjeta();
        calc.borde = new Color(0xDCE3F5);
        calc.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        calc.setLayout(new GridLayout(1, 2, 8, 0));
        calc.setAlignmentX(Component.LEFT_ALIGNMENT);
        calc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        calc.add(fila("Promedio", lblPromedioForm));
        calc.add(fila("Resultado", lblResultadoForm));
        t.add(calc);
        t.add(textoAyuda("Lo calcula el sistema, no se edita."));
        t.add(textoAyuda("Aprobado con promedio de 14 o mas."));
        DocumentListener calcular = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { vistaPreviaPromedio(); }
            public void removeUpdate(DocumentEvent e) { vistaPreviaPromedio(); }
            public void changedUpdate(DocumentEvent e) { vistaPreviaPromedio(); }
        };
        txtP1.getDocument().addDocumentListener(calcular);
        txtP2.getDocument().addDocumentListener(calcular);
        txtP3.getDocument().addDocumentListener(calcular);
        t.add(Box.createVerticalStrut(14));

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        botones.add(boton("Registrar", C_CRUD, Color.WHITE, e -> registrar()));
        botones.add(boton("Actualizar", new Color(0xE9ECFB), C_CRUD, e -> actualizar()));
        botones.add(boton("Eliminar", new Color(0xFDECEE), ERROR, e -> eliminar()));
        botones.add(boton("Limpiar", new Color(0xEEF1F6), TEXTO, e -> limpiarFormulario()));
        t.add(botones);
        t.add(Box.createVerticalStrut(10));
        t.add(textoAyuda("Seleccione una fila para editar o eliminar."));
        t.add(Box.createVerticalGlue());
        return t;
    }

    private void vistaPreviaPromedio() {
        Double p1 = numero(txtP1.getText());
        Double p2 = numero(txtP2.getText());
        Double p3 = numero(txtP3.getText());
        if (p1 == null || p2 == null || p3 == null) {
            lblPromedioForm.setText("-");
            lblResultadoForm.setText("-");
            lblResultadoForm.setForeground(TEXTO);
            return;
        }
        double prom = Estudiante.calcularPromedio(p1, p2, p3);  // la misma formula del modelo
        lblPromedioForm.setText(String.format("%.2f", prom));
        lblResultadoForm.setText(Estudiante.calcularResultado(prom));
        lblResultadoForm.setForeground(prom >= Estudiante.NOTA_APROBACION ? EXITO : ERROR);
    }

    private JComponent crearCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        Tarjeta t = new Tarjeta();
        t.setLayout(new BorderLayout(0, 12));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(tituloSeccion("Estudiantes registrados"), BorderLayout.WEST);
        lblContador.setFont(F_PEQUENA);
        lblContador.setForeground(TEXTO_SUAVE);
        cabecera.add(lblContador, BorderLayout.EAST);

        // buscador: los botones naranjas cambian la estrategia de busqueda (Strategy)
        JPanel segmentos = new JPanel(new GridLayout(1, 2, 4, 0));
        segmentos.setOpaque(false);
        String[] textosBusqueda = {"Por ID", "Por apellido"};
        for (int i = 0; i < 2; i++) {
            final int indice = i;
            botonesBusqueda[i] = boton(textosBusqueda[i], new Color(0xFFF4E0), C_STRATEGY, e -> cambiarBusqueda(indice));
            segmentos.add(botonesBusqueda[i]);
        }
        JPanel accionesBusqueda = new JPanel(new GridLayout(1, 2, 6, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(boton("Buscar", C_STRATEGY, Color.WHITE, e -> buscar()));
        accionesBusqueda.add(boton("Ver todos", new Color(0xEEF1F6), TEXTO, e -> {
            txtBuscar.setText("");
            refrescarTabla();
        }));
        txtBuscar.addActionListener(e -> buscar());
        JPanel buscador = new JPanel(new BorderLayout(8, 0));
        buscador.setOpaque(false);
        buscador.add(segmentos, BorderLayout.WEST);
        buscador.add(txtBuscar, BorderLayout.CENTER);
        buscador.add(accionesBusqueda, BorderLayout.EAST);
        JPanel arriba = new JPanel(new BorderLayout(0, 10));
        arriba.setOpaque(false);
        arriba.add(cabecera, BorderLayout.NORTH);
        arriba.add(buscador, BorderLayout.SOUTH);
        estilizarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(TARJETA);
        scroll.getVerticalScrollBar().setUI(new BarraFina());
        t.add(arriba, BorderLayout.NORTH);
        t.add(scroll, BorderLayout.CENTER);

        Tarjeta traza = new Tarjeta();
        traza.setLayout(new BorderLayout(0, 8));
        traza.setPreferredSize(new Dimension(0, 290));
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(tituloSeccion("Traza de patrones"), BorderLayout.WEST);
        cab.add(textoAyuda("Que patron intervino en cada paso"), BorderLayout.EAST);
        listaTraza.setCellRenderer(new RenderTraza());
        listaTraza.setBackground(TARJETA);
        listaTraza.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTraza.setFocusable(false);
        JScrollPane scrollTraza = new JScrollPane(listaTraza);
        scrollTraza.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollTraza.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollTraza.getVerticalScrollBar().setUI(new BarraFina());
        traza.add(cab, BorderLayout.NORTH);
        traza.add(scrollTraza, BorderLayout.CENTER);

        centro.add(t, BorderLayout.CENTER);
        centro.add(traza, BorderLayout.SOUTH);
        return centro;
    }

    private JComponent crearPanelPatrones() {
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        columna.setPreferredSize(new Dimension(320, 0));

        // ---- Observer
        tarjetaObserver.contenido.add(fila("Ultimo evento", lblEvento));
        tarjetaObserver.contenido.add(etiqueta("Suscritos (se encienden al recibir el aviso)"));
        JPanel chips = new JPanel(new GridLayout(2, 2, 6, 6));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        chips.add(chipAuditoria);
        chips.add(chipNotificacion);
        chips.add(chipEstadisticas);
        chips.add(chipVista);
        tarjetaObserver.contenido.add(chips);
        tarjetaObserver.contenido.add(Box.createVerticalStrut(10));
        tarjetaObserver.contenido.add(etiqueta("Lo que lleva el observador Estadisticas"));
        JPanel stats = new JPanel(new GridLayout(1, 3, 6, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        stats.add(fila("Aprobados", lblAprobados));
        stats.add(fila("No aprobados", lblNoAprobados));
        stats.add(fila("Prom. general", lblPromGeneral));
        lblAprobados.setForeground(EXITO);
        lblNoAprobados.setForeground(ERROR);
        tarjetaObserver.contenido.add(stats);

        // ---- Strategy
        tarjetaStrategy.contenido.add(fila("Contexto", valor("ControlEstudiante")));
        tarjetaStrategy.contenido.add(fila("Busqueda activa", lblBusquedaActiva));
        tarjetaStrategy.contenido.add(fila("Ultima busqueda", lblUltimaBusqueda));
        tarjetaStrategy.contenido.add(fila("Reporte activo", lblEstrategia));
        tarjetaStrategy.contenido.add(etiqueta("Elegir estrategia de reporte"));
        JPanel segmentos = new JPanel(new GridLayout(1, 2, 6, 0));
        segmentos.setOpaque(false);
        segmentos.setAlignmentX(Component.LEFT_ALIGNMENT);
        segmentos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        String[] textos = {"Aprobados", "No aprobados"};
        for (int i = 0; i < 2; i++) {
            final int indice = i;
            botonesEstrategia[i] = boton(textos[i], new Color(0xFFF4E0), C_STRATEGY, e -> cambiarEstrategia(indice));
            segmentos.add(botonesEstrategia[i]);
        }
        tarjetaStrategy.contenido.add(segmentos);
        tarjetaStrategy.contenido.add(Box.createVerticalStrut(8));
        JButton generar = boton("Generar reporte", C_STRATEGY, Color.WHITE, e -> generarReporte(estrategiaActual));
        generar.setAlignmentX(Component.LEFT_ALIGNMENT);
        generar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tarjetaStrategy.contenido.add(generar);
        tarjetaStrategy.contenido.add(Box.createVerticalStrut(8));
        tarjetaStrategy.contenido.add(fila("Ultimo reporte", lblUltimoReporte));

        columna.add(tarjetaObserver);
        columna.add(Box.createVerticalStrut(12));
        columna.add(tarjetaStrategy);
        columna.add(Box.createVerticalGlue());
        return columna;
    }

    private JComponent crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(TARJETA);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE),
                BorderFactory.createEmptyBorder(9, 20, 9, 20)));
        lblEstado.setFont(F_NEGRITA);
        lblEstado.setForeground(TEXTO_SUAVE);
        barra.add(lblEstado, BorderLayout.WEST);
        return barra;
    }

    // ============================================================
    //  Pestanas
    // ============================================================

    private JComponent crearBarraPestanas() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(14, 18, 0, 18));
        String[][] pestanas = {{"CRUD completo", "CRUD"}, {"Observer", "OBSERVER"}, {"Strategy", "STRATEGY"}, {"Reportes", "REPORTES"}};
        Color[] colores = {C_CRUD, C_OBSERVER, C_STRATEGY, TEXTO};
        for (int i = 0; i < pestanas.length; i++) {
            final String clave = pestanas[i][1];
            JButton b = boton(pestanas[i][0], Color.WHITE, colores[i], e -> mostrarPestana(clave));
            b.putClientProperty("color", colores[i]);
            b.putClientProperty("clave", clave);
            botonesPestana.add(b);
            barra.add(b);
        }
        mostrarPestanaVisual("CRUD");
        return barra;
    }

    private void mostrarPestana(String clave) {
        tarjetas.show(contenedor, clave);
        mostrarPestanaVisual(clave);
    }

    private void mostrarPestanaVisual(String clave) {
        for (JButton b : botonesPestana) {
            boolean activa = clave.equals(b.getClientProperty("clave"));
            Color c = (Color) b.getClientProperty("color");
            b.setBackground(activa ? c : Color.WHITE);
            b.setForeground(activa ? Color.WHITE : c);
        }
    }

    /** Arma una pestana: a la izquierda la demostracion y a la derecha que hace, ventaja y desventaja. */
    private JComponent pestana(JComponent demo, Color color, String queHace, String ventaja, String desventaja, JLabel dato) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        columna.setPreferredSize(new Dimension(380, 0));
        columna.add(tarjetaTexto("Que hace", queHace, color, null));
        columna.add(Box.createVerticalStrut(12));
        columna.add(tarjetaTexto("Ventaja (se ve aqui)", ventaja, EXITO, null));
        columna.add(Box.createVerticalStrut(12));
        columna.add(tarjetaTexto("Desventaja (se ve aqui)", desventaja, ERROR, dato));
        columna.add(Box.createVerticalGlue());
        p.add(demo, BorderLayout.CENTER);
        p.add(columna, BorderLayout.EAST);
        return p;
    }

    private static JComponent tarjetaTexto(String titulo, String texto, Color color, JLabel dato) {
        Tarjeta t = new Tarjeta();
        t.borde = color;
        t.grosor = 2;
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tt = new JLabel(titulo + "  ");
        tt.setFont(new Font(FAMILIA, Font.BOLD, 14));
        tt.setForeground(color);
        tt.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel cuerpo = new JLabel("<html><body style='width:265px'>" + texto + "</body></html>");
        cuerpo.setFont(F_NORMAL);
        cuerpo.setForeground(TEXTO);
        cuerpo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        t.add(tt);
        t.add(cuerpo);
        if (dato != null) {
            dato.setForeground(ERROR);
            dato.setAlignmentX(Component.LEFT_ALIGNMENT);
            dato.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            t.add(dato);
        }
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, t.getPreferredSize().height + 10));
        return t;
    }

    // ---------- Pestana Observer ----------
    private JComponent crearPestanaObserver() {
        Tarjeta demo = new Tarjeta();
        demo.setLayout(new BorderLayout(0, 12));
        demo.add(tituloSeccion("Observadores suscritos al control (registre, edite o elimine en la pestana CRUD)"), BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 4, 12, 0));
        columnas.setOpaque(false);
        columnas.add(columnaObservador("Auditoria", "Anota cada evento con la hora", obsAuditoria, recibidosAuditoria));
        columnas.add(columnaObservador("Notificacion", "Imprime el aviso en consola", obsNotificacion, recibidosNotificacion));
        columnas.add(columnaObservador("Estadisticas", "Cuenta aprobados y no aprobados", obsEstadisticas, recibidosEstadisticas));
        columnas.add(columnaObservador("Vista", "Refresca la tabla y el reporte", obsVista, recibidosVista));
        demo.add(columnas, BorderLayout.CENTER);
        demo.add(textoAyuda("Desmarque un observador y registre: el CRUD sigue igual, solo ese observador deja de recibir."), BorderLayout.SOUTH);
        return pestana(demo, C_OBSERVER,
                "Cuando el CRUD cambia, el control avisa a todos los observadores suscritos. El control no sabe quienes son ni que hacen con el aviso.",
                "Se agregan o se quitan observadores <b>sin tocar el CRUD</b>. El de Estadisticas es nuevo en este taller y no se cambio ni una linea de <i>registrar</i>: solo se suscribio.",
                "El flujo queda oculto. Si desmarca Estadisticas y registra a alguien, sus contadores quedan desactualizados para siempre, porque solo cuenta lo que le avisan. En <i>registrar</i> no hay ninguna pista de eso. Avisos entregados:",
                lblAvisos);
    }

    private JComponent columnaObservador(String nombre, String rol, ObservadorEstudiante obs, DefaultListModel<String> recibidos) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setOpaque(false);
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JLabel n = new JLabel(nombre);
        n.setFont(new Font(FAMILIA, Font.BOLD, 14));
        n.setForeground(C_OBSERVER);
        JCheckBox suscrito = new JCheckBox("Suscrito", true);
        suscrito.setOpaque(false);
        suscrito.setFont(F_NEGRITA);
        suscrito.setForeground(TEXTO);
        suscrito.addActionListener(e -> {
            // Observer: aqui se agrega o se quita el observador mientras el programa corre
            iniciarAccion(suscrito.isSelected() ? "Suscribir " + nombre : "Quitar " + nombre);
            tarjetaObserver.activar();
            if (suscrito.isSelected()) {
                control.agregarObservador(obs);
                trazar(C_OBSERVER, "OBSERVER", "control.agregarObservador(" + nombre + ")");
            } else {
                control.quitarObservador(obs);
                trazar(C_OBSERVER, "OBSERVER", "control.quitarObservador(" + nombre + "): ya no recibe avisos");
            }
            lblEstado.setForeground(TEXTO_SUAVE);
            lblEstado.setText(nombre + (suscrito.isSelected() ? " vuelve a recibir avisos." : " ya no recibe avisos. El CRUD no cambio."));
        });
        cab.add(n, BorderLayout.WEST);
        cab.add(suscrito, BorderLayout.EAST);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(cab, BorderLayout.NORTH);
        arriba.add(textoAyuda(rol), BorderLayout.SOUTH);
        JList<String> lista = new JList<>(recibidos);
        lista.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        lista.setBackground(new Color(0xF3FBF8));
        lista.setFocusable(false);
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0xCDEBDF)));
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new BarraFina());
        col.add(arriba, BorderLayout.NORTH);
        col.add(sp, BorderLayout.CENTER);
        return col;
    }

    // ---------- Pestana Strategy ----------
    private JComponent crearPestanaStrategy() {
        Tarjeta demo = new Tarjeta();
        demo.setLayout(new GridLayout(2, 1, 0, 16));

        // bloque 1: las dos busquedas con el mismo texto
        JPanel busq = new JPanel(new BorderLayout(0, 10));
        busq.setOpaque(false);
        JPanel cab1 = new JPanel(new BorderLayout(8, 6));
        cab1.setOpaque(false);
        cab1.add(tituloSeccion("Busqueda: las 2 estrategias con el mismo texto"), BorderLayout.NORTH);
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        txtComparar.addActionListener(e -> compararBusquedas());
        fila.add(txtComparar, BorderLayout.CENTER);
        fila.add(boton("Comparar las 2 busquedas", C_STRATEGY, Color.WHITE, e -> compararBusquedas()), BorderLayout.EAST);
        cab1.add(fila, BorderLayout.CENTER);
        JPanel col1 = new JPanel(new GridLayout(1, 2, 12, 0));
        col1.setOpaque(false);
        col1.add(columnaResultado("BusquedaPorIdStrategy", "El ID contiene el texto (ej. 434)", resPorId));
        col1.add(columnaResultado("BusquedaPorApellidoStrategy", "Los apellidos contienen el texto, sin tildes", resPorApellido));
        busq.add(cab1, BorderLayout.NORTH);
        busq.add(col1, BorderLayout.CENTER);

        // bloque 2: los dos reportes sobre la misma lista
        JPanel rep = new JPanel(new BorderLayout(0, 10));
        rep.setOpaque(false);
        JPanel cab2 = new JPanel(new BorderLayout(8, 0));
        cab2.setOpaque(false);
        cab2.add(tituloSeccion("Reporte: las 2 estrategias sobre la misma lista"), BorderLayout.WEST);
        cab2.add(boton("Aplicar las 2 estrategias", C_STRATEGY, Color.WHITE, e -> compararEstrategias()), BorderLayout.EAST);
        JPanel col2 = new JPanel(new GridLayout(1, 2, 12, 0));
        col2.setOpaque(false);
        col2.add(columnaResultado("ReporteAprobadosStrategy", "Promedio 14 o mas, del mayor al menor", resAprobados));
        col2.add(columnaResultado("ReporteNoAprobadosStrategy", "Promedio menor a 14, del menor al mayor", resNoAprobados));
        rep.add(cab2, BorderLayout.NORTH);
        rep.add(col2, BorderLayout.CENTER);

        demo.add(busq);
        demo.add(rep);
        return pestana(demo, C_STRATEGY,
                "Hay dos familias de algoritmos intercambiables: la busqueda (por ID o por apellido) y el reporte (aprobados o no aprobados). El control guarda una estrategia de cada familia y usa la que tenga asignada.",
                "Misma llamada, distinto resultado. Con el mismo texto, <b>buscar()</b> da resultados distintos en cada estrategia, y con la misma lista <b>seleccionar()</b> arma reportes distintos. Una busqueda nueva, por ejemplo por email, seria otra clase y el control no se toca.",
                "Quien elige tiene que conocer las clases (la interfaz las crea en <i>crearBusqueda</i> y <i>crearEstrategia</i>) y cada algoritmo nuevo es un archivo mas: ya son 4 estrategias y 2 interfaces. Para filtros tan cortos, un <i>if</i> seria mas corto.",
                null);
    }

    private JComponent columnaResultado(String clase, String regla, DefaultListModel<String> modelo) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setOpaque(false);
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JLabel n = new JLabel(clase);
        n.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        n.setForeground(C_STRATEGY);
        cab.add(n, BorderLayout.NORTH);
        cab.add(textoAyuda(regla), BorderLayout.SOUTH);
        JList<String> lista = new JList<>(modelo);
        lista.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        lista.setBackground(new Color(0xFFF8EC));
        lista.setFocusable(false);
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0xF4DDB4)));
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new BarraFina());
        col.add(cab, BorderLayout.NORTH);
        col.add(sp, BorderLayout.CENTER);
        return col;
    }

    // ---------- Pestana Reportes ----------
    private JComponent crearPestanaReportes() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));

        Tarjeta barra = new Tarjeta();
        barra.setLayout(new BorderLayout(12, 0));
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(tituloSeccion("Reportes por separado"));
        txt.add(textoAyuda("Cada boton elige una estrategia y llama al mismo generarReporte(). El reporte abierto se actualiza solo si cambia el CRUD."));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(boton("Reporte de aprobados", EXITO, Color.WHITE, e -> generarReporte(0)));
        acciones.add(boton("Reporte de no aprobados", ERROR, Color.WHITE, e -> generarReporte(1)));
        acciones.add(boton("Exportar a .txt", new Color(0xEEF1F6), TEXTO, e -> exportarReporte()));
        barra.add(txt, BorderLayout.CENTER);
        barra.add(acciones, BorderLayout.EAST);

        Tarjeta hoja = new Tarjeta();
        hoja.setLayout(new BorderLayout(0, 12));
        JPanel cab = new JPanel();
        cab.setOpaque(false);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        lblRepTitulo.setFont(new Font(FAMILIA, Font.BOLD, 20));
        lblRepTitulo.setForeground(TEXTO);
        lblRepInfo.setFont(F_NORMAL);
        lblRepInfo.setForeground(TEXTO_SUAVE);
        cab.add(lblRepTitulo);
        cab.add(Box.createVerticalStrut(4));
        cab.add(lblRepInfo);
        cab.add(Box.createVerticalStrut(12));
        JPanel resumen = new JPanel(new GridLayout(1, 4, 12, 0));
        resumen.setOpaque(false);
        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        resumen.add(cajaResumen("Estudiantes en el reporte", lblRepTotal));
        resumen.add(cajaResumen("Promedio del grupo", lblRepPromedio));
        resumen.add(cajaResumen("Promedio mas alto", lblRepAlto));
        resumen.add(cajaResumen("Promedio mas bajo", lblRepBajo));
        cab.add(resumen);
        estilizarTablaReporte();
        JScrollPane sp = new JScrollPane(tablaReporte);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getViewport().setBackground(TARJETA);
        sp.getVerticalScrollBar().setUI(new BarraFina());
        hoja.add(cab, BorderLayout.NORTH);
        hoja.add(sp, BorderLayout.CENTER);

        p.add(barra, BorderLayout.NORTH);
        p.add(hoja, BorderLayout.CENTER);
        return p;
    }

    private JComponent cajaResumen(String titulo, JLabel valor) {
        Tarjeta t = new Tarjeta();
        t.borde = new Color(0xE6E9F0);
        t.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));
        t.setLayout(new BorderLayout(0, 4));
        JLabel n = new JLabel(titulo);
        n.setFont(new Font(FAMILIA, Font.BOLD, 11));
        n.setForeground(TEXTO_SUAVE);
        valor.setFont(new Font(FAMILIA, Font.BOLD, 22));
        valor.setForeground(TEXTO);
        t.add(n, BorderLayout.NORTH);
        t.add(valor, BorderLayout.CENTER);
        return t;
    }

    private void pintarReporte() {
        if (reporteActual == null) return;
        boolean aprobados = estrategiaActual == 0;
        colorReporte = aprobados ? EXITO : ERROR;
        lblRepTitulo.setText(reporteActual.getTitulo());
        lblRepTitulo.setForeground(colorReporte);
        lblRepInfo.setText("Generado el " + reporteActual.getFecha() + " con la estrategia " + reporteActual.getEstrategia()
                + (aprobados ? ". Ordenado del mejor promedio al menor." : ". Ordenado del promedio mas bajo al mas alto."));
        lblRepTotal.setText(reporteActual.getTotal() + " de " + reporteActual.getTotalRegistrados()
                + String.format("  (%.0f%%)", reporteActual.getPorcentaje()));
        boolean vacio = reporteActual.getTotal() == 0;
        lblRepPromedio.setText(vacio ? "-" : String.format("%.2f", reporteActual.getPromedioGrupo()));
        lblRepAlto.setText(vacio ? "-" : String.format("%.2f", reporteActual.getPromedioMasAlto()));
        lblRepBajo.setText(vacio ? "-" : String.format("%.2f", reporteActual.getPromedioMasBajo()));
        modeloReporte.setRowCount(0);
        int n = 1;
        for (Estudiante e : reporteActual.getEstudiantes()) {
            modeloReporte.addRow(new Object[]{n++, e.getId(), e.getNombreCompleto(), e.getEmail(),
                    nota(e.getNotaP1()), nota(e.getNotaP2()), nota(e.getNotaP3()), nota(e.getPromedio())});
        }
        tablaReporte.repaint();
    }

    // ============================================================
    //  Utilidades
    // ============================================================

    /** Antes de cada accion se apagan las tarjetas, asi solo brillan los patrones que intervinieron. */
    private void iniciarAccion(String accion) {
        tarjetaObserver.apagar();
        tarjetaStrategy.apagar();
        chipAuditoria.apagar();
        chipNotificacion.apagar();
        chipEstadisticas.apagar();
        chipVista.apagar();
        modeloTraza.addElement(new Traza(null, accion, null, true));
    }

    private void trazar(Color color, String patron, String texto) {
        modeloTraza.addElement(new Traza(color, patron, texto, false));
        listaTraza.ensureIndexIsVisible(modeloTraza.size() - 1);
    }

    /** Lee las tres notas. Acepta coma o punto decimal. Si alguna falta o no es numero, avisa. */
    private double[] leerNotas() {
        JTextField[] campos = {txtP1, txtP2, txtP3};
        double[] notas = new double[3];
        for (int i = 0; i < 3; i++) {
            if (campos[i].getText().trim().isEmpty()) {
                mostrarResultado(Resultado.error("La nota P" + (i + 1) + " es obligatoria."));
                return null;
            }
            Double n = numero(campos[i].getText());
            if (n == null) {
                mostrarResultado(Resultado.error("La nota P" + (i + 1) + " debe ser un numero (ej. 15.5)."));
                return null;
            }
            notas[i] = n;
        }
        return notas;
    }

    private static Double numero(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String nota(double n) {
        return String.format("%.2f", n);
    }

    /** Nota sin ceros de sobra: 16 en vez de 16.00, 13.5 en vez de 13.50. */
    private static String corta(double n) {
        return java.math.BigDecimal.valueOf(n).stripTrailingZeros().toPlainString();
    }

    private void mostrarResultado(Resultado r) {
        lblEstado.setForeground(r.isExito() ? EXITO : ERROR);  // ya no se adivina leyendo el texto
        lblEstado.setText(r.getMensaje());
    }

    private void marcarBusqueda(int indice) {
        busquedaActual = indice;
        lblBusquedaActiva.setText(clasesBusqueda[indice]);
        for (int i = 0; i < 2; i++) {
            boolean activo = i == indice;
            botonesBusqueda[i].setBackground(activo ? C_STRATEGY : new Color(0xFFF4E0));
            botonesBusqueda[i].setForeground(activo ? Color.WHITE : C_STRATEGY);
        }
    }

    private void marcarEstrategia(int indice) {
        estrategiaActual = indice;
        lblEstrategia.setText(clasesEstrategia[indice]);
        for (int i = 0; i < 2; i++) {
            boolean activo = i == indice;
            botonesEstrategia[i].setBackground(activo ? C_STRATEGY : new Color(0xFFF4E0));
            botonesEstrategia[i].setForeground(activo ? Color.WHITE : C_STRATEGY);
        }
    }

    private void refrescarTabla() {
        refrescarTabla(control.listarTodos());
    }

    private void refrescarTabla(List<Estudiante> lista) {
        modeloTabla.setRowCount(0);
        for (Estudiante e : lista) {
            modeloTabla.addRow(new Object[]{e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
                    corta(e.getNotaP1()), corta(e.getNotaP2()), corta(e.getNotaP3()), nota(e.getPromedio()), e.getResultado()});
        }
        int total = control.listarTodos().size();
        lblContador.setText(lista.size() == total ? total + " estudiantes"
                : "mostrando " + lista.size() + " de " + total + " estudiantes");
    }

    private void limpiarFormulario() {
        for (JTextField c : new JTextField[]{txtId, txtApellidos, txtNombres, txtEmail, txtP1, txtP2, txtP3}) {
            c.setText("");
        }
        txtId.setEditable(true);
        txtId.setBackground(CAMPO);
        tabla.clearSelection();
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        Estudiante e = control.buscarPorId(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        if (e == null) return;
        txtId.setText(e.getId());
        txtId.setEditable(false);  // el ID se bloquea para que no lo cambien
        txtId.setBackground(new Color(0xE9ECF3));
        txtApellidos.setText(e.getApellidos());
        txtNombres.setText(e.getNombres());
        txtEmail.setText(e.getEmail());
        txtP1.setText(corta(e.getNotaP1()));
        txtP2.setText(corta(e.getNotaP2()));
        txtP3.setText(corta(e.getNotaP3()));
    }

    private void estilizarTabla() {
        tabla.setFont(F_NORMAL);
        tabla.setRowHeight(32);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xEEF0F5));
        tabla.setSelectionBackground(new Color(0xE6E9FB));
        tabla.setSelectionForeground(TEXTO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarSeleccion();
        });
        estilizarCabecera(tabla);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                if (!s) l.setBackground(r % 2 == 0 ? TARJETA : new Color(0xFAFBFD));
                l.setHorizontalAlignment(c >= 4 && c <= 7 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setFont(c == 0 ? new Font(Font.MONOSPACED, Font.BOLD, 12) : (c == 7 || c == 8 ? F_NEGRITA_12 : F_TABLA));
                if (c == 0) l.setForeground(C_CRUD);
                else if (c == 8) l.setForeground("Aprobado".equals(v) ? EXITO : CRUDEstudiantesGUI.ERROR);
                else l.setForeground(TEXTO);
                return l;
            }
        });
        int[] anchos = {92, 104, 84, 160, 48, 48, 48, 66, 104};
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
    }

    private void estilizarTablaReporte() {
        tablaReporte.setFont(F_NORMAL);
        tablaReporte.setRowHeight(32);
        tablaReporte.setShowVerticalLines(false);
        tablaReporte.setGridColor(new Color(0xEEF0F5));
        tablaReporte.setFillsViewportHeight(true);
        tablaReporte.setFocusable(false);
        tablaReporte.setRowSelectionAllowed(false);
        estilizarCabecera(tablaReporte);
        tablaReporte.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                l.setBackground(r % 2 == 0 ? TARJETA : new Color(0xFAFBFD));
                l.setHorizontalAlignment(c >= 4 || c == 0 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setFont(c == 1 ? new Font(Font.MONOSPACED, Font.BOLD, 13) : (c == 7 ? F_NEGRITA : F_NORMAL));
                l.setForeground(c == 7 ? colorReporte : (c == 1 ? C_CRUD : TEXTO));
                return l;
            }
        });
        int[] anchos = {40, 120, 280, 280, 70, 70, 70, 90};
        for (int i = 0; i < anchos.length; i++) tablaReporte.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
    }

    private static void estilizarCabecera(JTable t) {
        JTableHeader cabecera = t.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 34));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, f, r, c);
                l.setFont(new Font(FAMILIA, Font.BOLD, 12));
                l.setForeground(TEXTO_SUAVE);
                l.setBackground(new Color(0xF6F7FA));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(0, 6, 0, 6)));
                return l;
            }
        });
    }

    private static String elegirFuente() {
        List<String> disponibles = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Arial"}) {
            if (disponibles.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    private static JTextField campo(String ayuda) {
        JTextField c = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        c.setOpaque(false);
        c.setFont(F_NORMAL);
        c.setForeground(TEXTO);
        c.setBackground(CAMPO);
        c.setToolTipText(ayuda);
        c.setBorder(BorderFactory.createCompoundBorder(new BordeRedondo(BORDE, 10),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        c.setPreferredSize(new Dimension(180, 38));
        return c;
    }

    private static JButton boton(String texto, Color fondo, Color letra, java.awt.event.ActionListener accion) {
        JButton b = new JButton(texto);
        b.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                g2.dispose();
                super.paint(g, c);
            }
        });
        b.setFont(F_NEGRITA);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(accion);
        return b;
    }

    private static JLabel tituloSeccion(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(F_TITULO);
        l.setForeground(TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font(FAMILIA, Font.BOLD, 11));
        l.setForeground(TEXTO_SUAVE);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel textoAyuda(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(F_PEQUENA);
        l.setForeground(TEXTO_SUAVE);
        l.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel valor(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        l.setForeground(TEXTO);
        return l;
    }

    private static JPanel fila(String nombre, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        JLabel n = new JLabel(nombre);
        n.setFont(new Font(FAMILIA, Font.BOLD, 11));
        n.setForeground(TEXTO_SUAVE);
        p.add(n, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return p;
    }

    private static JLabel pastilla(String texto, Color color) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font(FAMILIA, Font.BOLD, 12));
        l.setForeground(Color.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        return l;
    }

    // ============================================================
    //  Componentes propios
    // ============================================================

    /** Panel blanco con esquinas redondeadas. */
    private static class Tarjeta extends JPanel {
        Color borde = BORDE;
        int grosor = 1;

        Tarjeta() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 14));
            g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 3, 18, 18);
            g2.setColor(TARJETA);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 18, 18);
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(grosor));
            g2.drawRoundRect(grosor / 2, grosor / 2, getWidth() - 1 - grosor, getHeight() - 4 - grosor, 18, 18);
            g2.dispose();
        }
    }

    /** Tarjeta de un patron: se resalta con su color cuando el patron interviene en la accion. */
    private static class TarjetaPatron extends Tarjeta {
        final JPanel contenido = new JPanel();
        private final Color color;
        private final JLabel estado = new JLabel("en espera");

        TarjetaPatron(String nombre, String descripcion, Color color) {
            this.color = color;
            setLayout(new BorderLayout(0, 10));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            JPanel cab = new JPanel(new BorderLayout());
            cab.setOpaque(false);
            JPanel izq = new JPanel();
            izq.setOpaque(false);
            izq.setLayout(new BoxLayout(izq, BoxLayout.Y_AXIS));
            JLabel n = new JLabel(nombre);
            n.setFont(new Font(FAMILIA, Font.BOLD, 14));
            n.setForeground(color);
            JLabel d = new JLabel(descripcion);
            d.setFont(F_PEQUENA);
            d.setForeground(TEXTO_SUAVE);
            izq.add(n);
            izq.add(d);
            estado.setFont(new Font(FAMILIA, Font.BOLD, 10));
            estado.setForeground(TEXTO_SUAVE);
            cab.add(izq, BorderLayout.WEST);
            cab.add(estado, BorderLayout.EAST);
            contenido.setOpaque(false);
            contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
            add(cab, BorderLayout.NORTH);
            add(contenido, BorderLayout.CENTER);
        }

        void activar() {
            borde = color;
            grosor = 3;
            estado.setText("ACTIVO");
            estado.setForeground(color);
            repaint();
        }

        void apagar() {
            borde = BORDE;
            grosor = 1;
            estado.setText("en espera");
            estado.setForeground(TEXTO_SUAVE);
            repaint();
        }
    }

    /** Chip de un observador: verde cuando recibio el ultimo aviso. */
    private static class Chip extends JLabel {
        final String nombre;
        private boolean encendido;

        Chip(String nombre) {
            super(nombre);
            this.nombre = nombre;
            setFont(new Font(FAMILIA, Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            apagar();
        }

        void encender() {
            encendido = true;
            setText("✓ " + nombre);
            setForeground(Color.WHITE);
            repaint();
        }

        void apagar() {
            encendido = false;
            setText(nombre);
            setForeground(TEXTO_SUAVE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(encendido ? C_OBSERVER : new Color(0xEEF1F5));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Una linea de la traza: patron que intervino y que hizo. */
    private static class Traza {
        final Color color;
        final String patron;
        final String texto;
        final boolean encabezado;

        Traza(Color color, String patron, String texto, boolean encabezado) {
            this.color = color;
            this.patron = patron;
            this.texto = texto;
            this.encabezado = encabezado;
        }
    }

    private static class RenderTraza extends JPanel implements ListCellRenderer<Traza> {
        private final JLabel etiqueta = new JLabel("", SwingConstants.CENTER);
        private final JLabel texto = new JLabel();
        private Color colorEtiqueta = C_SISTEMA;
        private boolean encabezado;

        RenderTraza() {
            setLayout(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            etiqueta.setFont(new Font(FAMILIA, Font.BOLD, 10));
            etiqueta.setForeground(Color.WHITE);
            etiqueta.setPreferredSize(new Dimension(78, 20));
            texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            add(etiqueta, BorderLayout.WEST);
            add(texto, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Traza> lista, Traza t, int i, boolean sel, boolean foco) {
            encabezado = t.encabezado;
            if (t.encabezado) {
                etiqueta.setText("");
                etiqueta.setPreferredSize(new Dimension(0, 22));
                texto.setText("▶ Accion: " + t.patron);
                texto.setFont(new Font(FAMILIA, Font.BOLD, 12));
                texto.setForeground(TEXTO);
                setBackground(new Color(0xF1F3F8));
            } else {
                colorEtiqueta = t.color;
                etiqueta.setText(t.patron);
                etiqueta.setPreferredSize(new Dimension(78, 20));
                texto.setText(t.texto);
                texto.setFont(F_MONO);
                texto.setForeground(TEXTO);
                setBackground(TARJETA);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!encabezado) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colorEtiqueta);
                Insets in = getInsets();
                g2.fillRoundRect(in.left, (getHeight() - 20) / 2, 78, 20, 20, 20);
                g2.dispose();
            }
        }
    }

    /** Barra de desplazamiento delgada y sin flechas. */
    private static class BarraFina extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xC9CED9);
            trackColor = TARJETA;
        }

        @Override
        protected JButton createDecreaseButton(int o) { return sinBoton(); }

        @Override
        protected JButton createIncreaseButton(int o) { return sinBoton(); }

        private JButton sinBoton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 3, r.y + 2, r.width - 6, r.height - 4, 8, 8);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) { return new Dimension(10, 10); }
    }

    /** Borde redondeado para los campos de texto. */
    private static class BordeRedondo extends AbstractBorder {
        private final Color color;
        private final int radio;

        BordeRedondo(Color color, int radio) {
            this.color = color;
            this.radio = radio;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radio, radio);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // si no se puede, se usa el aspecto por defecto
        }
        SwingUtilities.invokeLater(() -> new CRUDEstudiantesGUI().setVisible(true));
    }
}

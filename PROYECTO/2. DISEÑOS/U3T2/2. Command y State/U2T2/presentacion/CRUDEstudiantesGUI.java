package U2T2.presentacion;

import U2T2.logica.ControlEstudiante;
import U2T2.logica.command.*;
import U2T2.logica.state.NoAprobado;
import U2T2.modelo.Estudiante;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Presentación según la referencia: CRUD, Command, State y Reporte separados. */
@SuppressWarnings("serial")
public final class CRUDEstudiantesGUI extends JFrame {
    static final Color FONDO = new Color(0xF3F4F9), TARJETA = Color.WHITE;
    static final Color BORDE = new Color(0xE4E6EF), TEXTO = new Color(0x18212F);
    static final Color TEXTO_SUAVE = new Color(0x78808E), PRIMARIO = new Color(0x6155ED);
    static final Color EXITO = new Color(0x119D80), ERROR = new Color(0xCE4357);
    static final Color GRIS_BOTON = new Color(0xEFEDFD), NARANJA = new Color(0xDF9000);
    static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    private final ControlEstudiante control = new ControlEstudiante();
    private final InvocadorComandos invocador = new InvocadorComandos();
    private final JTextField txtId = campo("id"), txtApellidos = campo("apellidos"), txtNombres = campo("nombres");
    private final JTextField txtEmail = campo("email"), txtP1 = campo("notaP1"), txtP2 = campo("notaP2"), txtP3 = campo("notaP3");
    private final JTextField txtPromedio = campo("promedio"), txtResultado = campo("resultado"), txtBuscar = campo("buscar");
    private final JComboBox<String> cmbBusqueda = new JComboBox<>(new String[]{"Por ID", "Por Apellidos", "Por Nombres", "Por Email"});
    private final TablaEstudiantes tabla = new TablaEstudiantes(), tablaReporte = new TablaEstudiantes();
    private final JLabel lblEstado = new JLabel("Listo para un nuevo registro."), lblContador = new JLabel("0 estudiantes");
    private final JLabel lblHistorial = dato("0 comandos pendientes"), lblUltimoComando = dato("Sin operaciones");
    private final JLabel lblEstadoCommand = estado("EN ESPERA", TEXTO_SUAVE), lblEstadoState = estado("EN ESPERA", TEXTO_SUAVE);
    private final JLabel lblEstadoReporte = estado("EN ESPERA", TEXTO_SUAVE);
    private final JLabel lblEstudianteState = dato("Seleccione o registre un estudiante");
    private final JLabel lblResultadoState = dato("Sin estado seleccionado"), lblTransicion = dato("Sin transiciones");
    private final JLabel lblResumenState = dato("0 aprobados · 0 no aprobados"), lblUltimoReporte = dato("Sin consultar");
    private final JLabel lblTotalReporte = dato("0 estudiantes no aprobados"), lblTotalPaginaReporte = new JLabel();
    private final DefaultListModel<String> modeloHistorial = new DefaultListModel<>(), modeloTraza = new DefaultListModel<>();
    private final List<String[]> trazas = new ArrayList<>();
    private final CardLayout paginas = new CardLayout();
    private final JPanel contenido = new JPanel(paginas);
    private JPanel panelCommand, panelState, panelResumenReporte;
    private final List<JButton> navegacion = new ArrayList<>();
    private String vista = "CRUD completo", filtroEstado = "Todos";
    private int comandosEjecutados, transiciones;
    private final java.util.Map<String, String> cambiosPorEstudiante = new java.util.HashMap<>();
    private final JList<String> listaTraza = new JList<>(modeloTraza);
    private final JTextArea areaHistorial = area("historialPatron", new Color(0xEFEDFF));
    private final JTextArea areaEjecuciones = area("ejecucionesPatron", new Color(0xE5F6F0));
    private final JTextArea areaAprobados = area("aprobadosState", new Color(0xE5F6F0));
    private final JTextArea areaNoAprobados = area("noAprobadosState", new Color(0xFFF0F1));
    private final JLabel lblDatosCommand = dato("Sin comandos"), lblDatosState = dato("Sin estudiantes");

    public CRUDEstudiantesGUI() {
        super("CRUD Estudiantes - Command y State");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setMinimumSize(new Dimension(1180, 700));
        JPanel raiz = new JPanel(new BorderLayout()); raiz.setBackground(FONDO);
        raiz.add(crearEncabezado(), BorderLayout.NORTH);
        JPanel zona = new JPanel(new BorderLayout(0, 16)); zona.setOpaque(false);
        zona.setBorder(BorderFactory.createEmptyBorder(16, 22, 14, 22)); zona.add(crearNavegacion(), BorderLayout.NORTH);
        contenido.setOpaque(false); contenido.add(crearEspacioCrud(), "CRUD"); contenido.add(crearPaginaReporte(), "Reporte");
        contenido.add(crearDemostracion(true), "Command"); contenido.add(crearDemostracion(false), "State");
        zona.add(contenido, BorderLayout.CENTER); raiz.add(zona, BorderLayout.CENTER); raiz.add(crearBarraEstado(), BorderLayout.SOUTH);
        setContentPane(raiz);
        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) cargarSeleccion(); });
        DocumentListener notas = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { mostrarCalculo(); }
            public void removeUpdate(DocumentEvent e) { mostrarCalculo(); }
            public void changedUpdate(DocumentEvent e) { mostrarCalculo(); }
        };
        txtP1.getDocument().addDocumentListener(notas); txtP2.getDocument().addDocumentListener(notas); txtP3.getDocument().addDocumentListener(notas);
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1600, pantalla.width), Math.min(960, pantalla.height)); setLocationRelativeTo(null);
        cambiarVista("CRUD completo"); refrescar();
    }

    private JComponent crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout(20, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x191E37), getWidth(), 0, new Color(0x2D3067)));
                g2.fillRect(0, 0, getWidth(), getHeight()); g2.dispose();
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        JPanel textos = vertical(); JLabel titulo = new JLabel("Gestión de Estudiantes");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24)); titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("CRUD con notas y patrones de comportamiento (Command y State)");
        subtitulo.setFont(FUENTE); subtitulo.setForeground(new Color(0xBCC1D7));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT); titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        textos.add(titulo); textos.add(Box.createVerticalStrut(6)); textos.add(subtitulo); panel.add(textos, BorderLayout.CENTER);
        JPanel insignias = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5)); insignias.setOpaque(false);
        insignias.add(boton("Command", PRIMARIO, Color.WHITE, () -> cambiarVista("Command")));
        insignias.add(boton("State", EXITO, Color.WHITE, () -> cambiarVista("State")));
        insignias.add(boton("Reporte", NARANJA, Color.WHITE, () -> cambiarVista("Reporte")));
        panel.add(insignias, BorderLayout.EAST); return panel;
    }
    private JComponent crearNavegacion() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); panel.setOpaque(false);
        for (String nombre : new String[]{"CRUD completo", "Command", "State", "Reporte"}) {
            JButton b = boton(nombre, TARJETA, colorVista(nombre), () -> cambiarVista(nombre));
            b.setName("vista" + nombre); navegacion.add(b); panel.add(b);
        }
        return panel;
    }
    private JComponent crearEspacioCrud() {
        JPanel panel = new JPanel(new BorderLayout(18, 0)); panel.setOpaque(false);
        JScrollPane formulario = scrollSinBorde(crearFormulario()); formulario.setPreferredSize(new Dimension(310, 0));
        panel.add(formulario, BorderLayout.WEST);
        JPanel centro = new JPanel(new BorderLayout(0, 18)); centro.setOpaque(false);
        centro.add(crearPanelTabla(), BorderLayout.CENTER); centro.add(crearTraza(), BorderLayout.SOUTH); panel.add(centro, BorderLayout.CENTER);
        JPanel patrones = vertical();
        panelCommand = crearPanelCommand(); panelState = crearPanelState(); panelResumenReporte = crearResumenReporte();
        for (JPanel tarjeta : new JPanel[]{panelCommand, panelState, panelResumenReporte}) {
            tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT); patrones.add(tarjeta); patrones.add(Box.createVerticalStrut(16));
        }
        patrones.add(Box.createVerticalGlue());
        JScrollPane scroll = scrollSinBorde(patrones); scroll.setPreferredSize(new Dimension(350, 0)); panel.add(scroll, BorderLayout.EAST); return panel;
    }
    private JComponent crearFormulario() {
        JPanel panel = tarjeta(); panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(tituloSeccion("Datos del estudiante")); panel.add(ayuda("Los campos con * son obligatorios")); panel.add(Box.createVerticalStrut(12));
        agregarCampo(panel, "ID ESPE * · L y 8 dígitos", txtId); txtId.setToolTipText("Ejemplo: L00434011"); panel.add(Box.createVerticalStrut(10));
        agregarCampo(panel, "Apellidos *", txtApellidos); panel.add(Box.createVerticalStrut(10));
        agregarCampo(panel, "Nombres *", txtNombres); panel.add(Box.createVerticalStrut(10));
        agregarCampo(panel, "Email * · @espe.edu.ec", txtEmail); panel.add(Box.createVerticalStrut(12));
        JPanel notas = new JPanel(new GridLayout(1, 3, 8, 0)); notas.setOpaque(false);
        notas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62)); notas.setAlignmentX(Component.LEFT_ALIGNMENT);
        notas.add(grupoCampo("P1 *", txtP1)); notas.add(grupoCampo("P2 *", txtP2)); notas.add(grupoCampo("P3 *", txtP3));
        panel.add(notas); txtP1.setToolTipText("De 0 a 20"); txtP2.setToolTipText("De 0 a 20"); txtP3.setToolTipText("De 0 a 20"); panel.add(Box.createVerticalStrut(10));
        txtPromedio.setEditable(false); txtResultado.setEditable(false);
        txtPromedio.setBackground(new Color(0xEDF0F6)); txtResultado.setBackground(new Color(0xEDF0F6));
        agregarCampo(panel, "Promedio (calculado)", txtPromedio); panel.add(Box.createVerticalStrut(10));
        agregarCampo(panel, "Resultado (calculado)", txtResultado); panel.add(Box.createVerticalStrut(16));
        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8)); botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT); botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        botones.add(boton("Registrar", PRIMARIO, Color.WHITE, () -> guardar(false)));
        botones.add(boton("Actualizar", GRIS_BOTON, PRIMARIO, () -> guardar(true)));
        botones.add(boton("Eliminar", new Color(0xFBEDF0), ERROR, this::eliminar));
        botones.add(boton("Limpiar", new Color(0xF0F1F6), TEXTO, this::limpiar));
        panel.add(botones);
        panel.add(Box.createVerticalGlue()); panel.setPreferredSize(new Dimension(310, panel.getPreferredSize().height)); return panel;
    }
    private JComponent crearPanelTabla() {
        JPanel panel = tarjeta(); panel.setLayout(new BorderLayout(0, 12)); JPanel arriba = vertical();
        JPanel titulo = new JPanel(new BorderLayout()); titulo.setOpaque(false); titulo.add(tituloSeccion("Estudiantes registrados"), BorderLayout.WEST);
        lblContador.setFont(FUENTE); lblContador.setForeground(TEXTO_SUAVE);
        lblContador.setPreferredSize(new Dimension(140, 20)); lblContador.setHorizontalAlignment(SwingConstants.RIGHT);
        titulo.add(lblContador, BorderLayout.EAST);
        arriba.add(titulo); arriba.add(Box.createVerticalStrut(12));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); filtros.setOpaque(false);
        filtros.add(boton("Todos (State)", GRIS_BOTON, PRIMARIO, () -> filtrarEstado("Todos")));
        filtros.add(boton("No aprobados (State)", new Color(0xE8F6F1), EXITO, () -> filtrarEstado("No aprobados")));
        arriba.add(filtros); arriba.add(Box.createVerticalStrut(10));
        JPanel busqueda = new JPanel(new BorderLayout(6, 0)); busqueda.setOpaque(false);
        cmbBusqueda.setFont(FUENTE); cmbBusqueda.setBackground(TARJETA); cmbBusqueda.setPreferredSize(new Dimension(125, 34));
        cmbBusqueda.addActionListener(e -> refrescar()); txtBuscar.addActionListener(e -> refrescar());
        busqueda.add(cmbBusqueda, BorderLayout.WEST); busqueda.add(txtBuscar, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0)); acciones.setOpaque(false);
        acciones.add(boton("Buscar", GRIS_BOTON, PRIMARIO, this::refrescar));
        acciones.add(boton("Ver todos", new Color(0xF0F1F6), TEXTO, () -> { txtBuscar.setText(""); filtroEstado = "Todos"; refrescar(); }));
        busqueda.add(acciones, BorderLayout.EAST); arriba.add(busqueda); panel.add(arriba, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tabla); scroll.setBorder(BorderFactory.createLineBorder(BORDE)); scroll.getViewport().setBackground(TARJETA);
        panel.add(scroll, BorderLayout.CENTER); return panel;
    }
    private JComponent crearTraza() {
        JPanel panel = tarjeta(); panel.setLayout(new BorderLayout(0, 12)); panel.setPreferredSize(new Dimension(0, 225));
        JPanel cabecera = new JPanel(new BorderLayout()); cabecera.setOpaque(false);
        cabecera.add(tituloSeccion("Traza de patrones"), BorderLayout.WEST);
        JLabel ayuda = new JLabel("Qué patrón intervino en cada paso"); ayuda.setFont(FUENTE); ayuda.setForeground(TEXTO_SUAVE);
        cabecera.add(ayuda, BorderLayout.EAST); panel.add(cabecera, BorderLayout.NORTH);
        JList<String> lista = listaTraza; lista.setName("trazaPatrones");
        lista.setCellRenderer((l, valor, i, seleccionado, foco) -> {
            int corte = valor.indexOf('|'); String patron = valor.substring(0, corte), texto = valor.substring(corte + 1);
            JPanel fila = new JPanel(new BorderLayout(10, 0)); fila.setBackground(i % 2 == 0 ? TARJETA : new Color(0xF5F5FA));
            fila.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));
            JLabel etiqueta = new JLabel(patron.toUpperCase(Locale.ROOT), SwingConstants.CENTER);
            etiqueta.setOpaque(true); etiqueta.setBackground(colorVista(patron)); etiqueta.setForeground(Color.WHITE);
            etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 11)); etiqueta.setPreferredSize(new Dimension(88, 22));
            JLabel detalle = new JLabel(texto); detalle.setFont(new Font("Consolas", Font.PLAIN, 12)); detalle.setToolTipText(texto);
            fila.add(etiqueta, BorderLayout.WEST); fila.add(detalle, BorderLayout.CENTER); return fila;
        });
        JScrollPane scroll = new JScrollPane(lista); scroll.setBorder(BorderFactory.createLineBorder(BORDE)); panel.add(scroll, BorderLayout.CENTER); return panel;
    }
    private JPanel crearPanelCommand() {
        JPanel panel = tarjetaPatron("COMMAND", "Encapsula las acciones y permite deshacer", PRIMARIO, lblEstadoCommand);
        contenidoPatron(panel, "Último comando", lblUltimoComando); contenidoPatron(panel, "Historial", lblHistorial);
        JPanel acciones = new JPanel(new GridLayout(1, 2, 8, 0)); acciones.setOpaque(false);
        acciones.setAlignmentX(Component.LEFT_ALIGNMENT); acciones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        acciones.add(boton("Deshacer", GRIS_BOTON, PRIMARIO, this::deshacer));
        acciones.add(boton("Ver historial", GRIS_BOTON, PRIMARIO, () -> cambiarVista("Command"))); panel.add(acciones);
        terminarTarjeta(panel); return panel;
    }
    private JPanel crearPanelState() {
        JPanel panel = tarjetaPatron("STATE", "El estudiante cambia según su promedio", EXITO, lblEstadoState);
        contenidoPatron(panel, "Estudiante", lblEstudianteState); contenidoPatron(panel, "Estado actual", lblResultadoState);
        contenidoPatron(panel, "Última transición", lblTransicion);

        lblResumenState.setAlignmentX(Component.LEFT_ALIGNMENT); panel.add(lblResumenState); panel.add(Box.createVerticalStrut(10));
        JPanel acciones = new JPanel(new GridLayout(1, 2, 8, 0)); acciones.setOpaque(false);
        acciones.setAlignmentX(Component.LEFT_ALIGNMENT); acciones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        acciones.add(boton("Todos", new Color(0xE8F6F1), EXITO, () -> filtrarEstado("Todos")));
        acciones.add(boton("No aprobados", new Color(0xE8F6F1), EXITO, () -> filtrarEstado("No aprobados"))); panel.add(acciones);
        terminarTarjeta(panel); return panel;
    }
    private JPanel crearResumenReporte() {
        JPanel panel = tarjetaPatron("REPORTE", "Solo estudiantes no aprobados", NARANJA, lblEstadoReporte);
        contenidoPatron(panel, "Último reporte", lblUltimoReporte); contenidoPatron(panel, "Registros disponibles", lblTotalReporte);
        JButton abrir = boton("Abrir reporte de no aprobados", NARANJA, Color.WHITE, this::abrirReporte);
        abrir.setAlignmentX(Component.LEFT_ALIGNMENT); abrir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38)); panel.add(abrir);
        terminarTarjeta(panel); return panel;
    }
    private JComponent crearPaginaReporte() {
        JPanel panel = tarjeta(); panel.setLayout(new BorderLayout(0, 18));
        JPanel cab = vertical(); cab.add(tituloSeccion("Reporte de estudiantes no aprobados"));
        cab.add(ayuda("Promedio menor a 14.00 · Independiente de los filtros del CRUD"));
        lblTotalPaginaReporte.setFont(FUENTE_NEGRITA); lblTotalPaginaReporte.setForeground(NARANJA);
        lblTotalPaginaReporte.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTotalPaginaReporte.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        cab.add(Box.createVerticalStrut(12)); cab.add(lblTotalPaginaReporte); panel.add(cab, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tablaReporte); scroll.setBorder(BorderFactory.createLineBorder(BORDE)); panel.add(scroll, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT)); acciones.setOpaque(false);
        acciones.add(boton("Volver al CRUD", GRIS_BOTON, TEXTO, () -> cambiarVista("CRUD completo")));
        acciones.add(boton("Abrir ventana de reporte", NARANJA, Color.WHITE, this::abrirReporte)); panel.add(acciones, BorderLayout.SOUTH); return panel;
    }
    private JComponent crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout()); panel.setBackground(TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE), BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        lblEstado.setFont(FUENTE_NEGRITA); lblEstado.setForeground(TEXTO_SUAVE); panel.add(lblEstado, BorderLayout.CENTER); return panel;
    }
    private void cambiarVista(String nombre) {
        vista = nombre; paginas.show(contenido, nombre.equals("CRUD completo") ? "CRUD" : nombre);
        for (JButton b : navegacion) {
            boolean activo = b.getText().equals(nombre);
            b.setBackground(activo ? (nombre.equals("CRUD completo") ? TEXTO : colorVista(nombre)) : TARJETA);
            b.setForeground(activo ? Color.WHITE : colorVista(b.getText())); b.repaint();
        }
        actualizarDemostraciones();
        if (nombre.equals("Reporte")) { actualizarReporte(); registrarConsultaReporte(); }
        contenido.revalidate(); contenido.repaint();
    }
    private void filtrarEstado(String filtro) {
        filtroEstado = filtro; txtBuscar.setText(""); refrescar();
        trazar("State", "Consulta estaAprobado(): " + filtro + " · " + tabla.getRowCount() + " registros");
    }
    private void registrarConsultaReporte() {
        lblEstadoReporte.setText("CONSULTADO"); lblEstadoReporte.setForeground(NARANJA);
        lblUltimoReporte.setText(control.listarNoAprobados().size() + " no aprobados · " + java.time.LocalTime.now().withNano(0));
        trazar("Reporte", "listarNoAprobados(): " + control.listarNoAprobados().size() + " registros");
    }
    private void abrirReporte() {
        registrarConsultaReporte();
        new ReporteNoAprobados(this, control).setVisible(true);
    }
    private void actualizarReporte() {
        List<Estudiante> lista = control.listarNoAprobados(); tablaReporte.mostrar(lista);
        lblTotalReporte.setText(lista.size() + " estudiantes no aprobados");
        lblTotalPaginaReporte.setText(lista.isEmpty() ? "No hay estudiantes no aprobados." : "Total de estudiantes no aprobados: " + lista.size());
    }
    private void trazar(String patron, String detalle) {
        trazas.add(new String[]{patron, detalle}); if (trazas.size() > 200) trazas.remove(0);
        modeloTraza.clear(); for (int i = Math.max(0, trazas.size() - 60); i < trazas.size(); i++) {
            String[] t = trazas.get(i); modeloTraza.addElement(t[0] + "|" + t[1]);
        }
        listaTraza.ensureIndexIsVisible(modeloTraza.size() - 1);
    }
    private void registrarEstado(Estudiante anterior, Estudiante actual) {
        String origen = anterior == null ? "Inicial" : anterior.getResultado();
        if (anterior != null && !origen.equals(actual.getResultado())) transiciones++;
        cambiosPorEstudiante.put(actual.getId(), origen + " → " + actual.getResultado()); mostrarEstadoEstudiante(actual);
        trazar("State", "Promedio " + actual.getPromedio() + ": " + origen + " -> " + actual.getResultado());
        trazar("State", "Estado concreto: " + actual.getEstado().getClass().getSimpleName());
    }
    private void mostrarEstadoEstudiante(Estudiante e) {
        lblEstudianteState.setText(e.getId() + " · " + e.getNombres());
        lblTransicion.setText(cambiosPorEstudiante.getOrDefault(e.getId(), "Sin cambios registrados"));
        lblResultadoState.setText(e.getResultado() + " · Promedio " + e.getPromedio());
        lblResultadoState.setForeground(e.estaAprobado() ? EXITO : ERROR); lblEstadoState.setText("ACTIVO"); lblEstadoState.setForeground(EXITO);
    }
    private void ejecutar(ComandoEstudiante comando, String id) {
        Estudiante anterior = control.obtenerCopia(id);
        trazar("Control", "Acción: " + comando.getDescripcion());
        trazar("Command", "InvocadorComandos.ejecutar(" + comando.getClass().getSimpleName() + ") · " + comando.getDescripcion());
        String resultado = invocador.ejecutar(comando); mostrarResultado(resultado);
        if (!comando.fueExitoso()) {
            lblEstadoCommand.setText("RECHAZADO"); trazar("Command", "Validación rechazada; historial sin cambios"); actualizarDemostraciones(); return;
        }
        comandosEjecutados++; lblEstadoCommand.setText("EJECUTADO"); lblEstadoCommand.setForeground(PRIMARIO);
        lblUltimoComando.setText(comando.getDescripcion()); trazar("Command", "Comando guardado en historial para deshacer");
        Estudiante actual = control.obtenerCopia(id);
        if (actual != null) registrarEstado(anterior, actual);
        else {
            lblEstudianteState.setText(id + " eliminado"); lblResultadoState.setText("Fuera del registro"); lblEstadoState.setText("SIN SELECCIÓN");
            trazar("Control", "Estudiante eliminado del registro y del reporte");
        }
        limpiar(); refrescar();
    }
    private void deshacer() {
        List<Estudiante> antes = control.listarTodos(); int pendientes = invocador.verHistorial().size();
        String resultado = invocador.deshacerUltimo(); mostrarResultado(resultado);
        if (invocador.verHistorial().size() == pendientes) return;
        lblEstadoCommand.setText("DESHECHO"); lblUltimoComando.setText(resultado);
        trazar("Command", "InvocadorComandos.deshacerUltimo(): " + resultado);
        boolean restaurado = false;
        for (Estudiante actual : control.listarTodos()) {
            Estudiante previo = antes.stream().filter(e -> e.getId().equals(actual.getId())).findFirst().orElse(null);
            if (previo == null || !previo.equals(actual)) { registrarEstado(previo, actual); restaurado = true; break; }
        }
        if (!restaurado && antes.size() > control.listarTodos().size()) {
            lblEstudianteState.setText("Registro deshecho"); lblResultadoState.setText("Fuera del registro"); lblEstadoState.setText("SIN SELECCIÓN");
        }
        limpiar(); refrescar();
    }
    private List<Estudiante> buscarCoincidencias() {
        String criterio = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        return control.listarTodos().stream().filter(e -> filtroEstado.equals("Todos") || !e.estaAprobado()).filter(e -> {
            String valor;
            switch (cmbBusqueda.getSelectedIndex()) {
                case 1: valor = e.getApellidos(); break;
                case 2: valor = e.getNombres(); break;
                case 3: valor = e.getEmail(); break;
                default: valor = e.getId();
            }
            return valor.toLowerCase(Locale.ROOT).contains(criterio);
        }).collect(Collectors.toList());
    }

    private void guardar(boolean actualizar) {
        if (actualizar && txtId.isEditable()) {
            mostrarResultado("Error: Seleccione un estudiante de la tabla para actualizar.");
            return;
        }
        if (!actualizar && !txtId.isEditable()) {
            mostrarResultado("Error: Pulse Limpiar para registrar un nuevo estudiante.");
            return;
        }
        try {
            BigDecimal p1 = leerNota(txtP1), p2 = leerNota(txtP2), p3 = leerNota(txtP3);
            ComandoEstudiante comando = actualizar
                    ? new ActualizarEstudianteComando(control, txtId.getText(), txtApellidos.getText(), txtNombres.getText(), txtEmail.getText(), p1, p2, p3)
                    : new RegistrarEstudianteComando(control, txtId.getText(), txtApellidos.getText(), txtNombres.getText(), txtEmail.getText(), p1, p2, p3);
            ejecutar(comando, control.normalizarId(txtId.getText()));
        } catch (IllegalArgumentException e) {
            mostrarResultado("Error: " + e.getMessage());
        }
    }

    private void eliminar() {
        if (txtId.isEditable()) {
            mostrarResultado("Error: Seleccione un estudiante de la tabla para eliminar.");
            return;
        }
        ComandoEstudiante comando = new EliminarEstudianteComando(control, txtId.getText());
        ejecutar(comando, txtId.getText());
    }

    private void refrescar() {
        List<Estudiante> lista = buscarCoincidencias(); tabla.mostrar(lista);
        lblContador.setText(lista.size() + " / " + control.listarTodos().size() + " estudiantes");
        List<String> historial = invocador.verHistorial(); modeloHistorial.clear();
        for (int i = historial.size() - 1; i >= 0; i--) modeloHistorial.addElement(historial.get(i));
        lblHistorial.setText(historial.size() + " pendientes · " + comandosEjecutados + " ejecutados");
        int noAprobados = control.listarNoAprobados().size();
        lblResumenState.setText((control.listarTodos().size() - noAprobados) + " aprobados · " + noAprobados + " no aprobados");
        actualizarReporte(); actualizarDemostraciones();
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        String id = tabla.getValueAt(fila, 0).toString();
        Estudiante e = control.obtenerCopia(id);
        if (e == null) return;
        txtId.setText(e.getId());
        txtId.setEditable(false);
        txtId.setBackground(new Color(0xF1F3F8));
        txtApellidos.setText(e.getApellidos());
        txtNombres.setText(e.getNombres());
        txtEmail.setText(e.getEmail());
        txtP1.setText(e.getNotaP1().toPlainString());
        txtP2.setText(e.getNotaP2().toPlainString());
        txtP3.setText(e.getNotaP3().toPlainString());
        mostrarEstadoEstudiante(e);
    }

    private void limpiar() {
        tabla.clearSelection();
        for (JTextField campo : new JTextField[]{txtId, txtApellidos, txtNombres, txtEmail, txtP1, txtP2, txtP3, txtPromedio, txtResultado}) campo.setText("");
        txtId.setEditable(true);
        txtId.setBackground(TARJETA);
    }

    private void mostrarCalculo() {
        try {
            BigDecimal promedio = Estudiante.calcularPromedio(leerNota(txtP1), leerNota(txtP2), leerNota(txtP3));
            txtPromedio.setText(promedio.toPlainString());
            txtResultado.setText(new NoAprobado().actualizar(promedio).getNombre());
        } catch (IllegalArgumentException e) {
            txtPromedio.setText("");
            txtResultado.setText("");
        }
    }

    private static BigDecimal leerNota(JTextField campo) {
        String valor = campo.getText().trim();
        if (!valor.matches("[0-9]+(?:[.,][0-9]+)?"))
            throw new IllegalArgumentException("Las tres notas son obligatorias y deben ser decimales entre 0 y 20.");
        return new BigDecimal(valor.replace(',', '.'));
    }
    private void mostrarResultado(String mensaje) {
        lblEstado.setForeground(mensaje.startsWith("Error") || mensaje.startsWith("No ") ? ERROR : EXITO);
        lblEstado.setText(mensaje);
    }
    private JComponent crearDemostracion(boolean command) {
        JPanel pagina = new JPanel(new BorderLayout(18, 0)); pagina.setOpaque(false);
        JPanel demostracion = tarjeta(); demostracion.setLayout(new BorderLayout(0, 18));
        JPanel cab = new JPanel(new BorderLayout(10, 0)); cab.setOpaque(false);
        cab.add(tituloSeccion(command ? "Una acción, un comando; un historial para deshacer" : "La misma colección, dos estados académicos"), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); acciones.setOpaque(false);
        acciones.add(boton(command ? "Actualizar historial" : "Evaluar estados", GRIS_BOTON, PRIMARIO, () -> {
            trazar(command ? "Command" : "State", command ? "Consulta del historial del invocador" : "Consulta de estados concretos de los estudiantes");
            actualizarDemostraciones();
            mostrarResultado(command ? "Command: historial actualizado." : "State: estados académicos consultados.");
        }));
        if (command) acciones.add(boton("Deshacer último", PRIMARIO, Color.WHITE, this::deshacer));
        cab.add(acciones, BorderLayout.EAST); demostracion.add(cab, BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 12, 0)); columnas.setOpaque(false);
        columnas.add(columnaDemostracion(command ? "Comandos pendientes (último primero)" : "Aprobado · Promedio ≥ 14.00", command ? areaHistorial : areaAprobados, command ? PRIMARIO : EXITO));
        columnas.add(columnaDemostracion(command ? "Ejecución y deshacer (traza real)" : "No aprobado · Promedio < 14.00", command ? areaEjecuciones : areaNoAprobados, command ? EXITO : ERROR));
        demostracion.add(columnas, BorderLayout.CENTER);
        demostracion.add(ayuda(command ? "Los mismos comandos del CRUD. Deshacer restaura todos los datos, notas y estado." : "Estudiante delega el resultado en EstadoAcademico. Edite las notas en el CRUD para observar las transiciones."), BorderLayout.SOUTH);
        pagina.add(demostracion, BorderLayout.CENTER);
        JPanel explicaciones = vertical();
        if (command) {
            explicaciones.add(explicacion("Qué hace", "Command convierte Registrar, Actualizar y Eliminar en objetos que cumplen ComandoEstudiante. InvocadorComandos ejecuta cada acción y conserva las exitosas.", PRIMARIO, null));
            explicaciones.add(Box.createVerticalStrut(16));
            explicaciones.add(explicacion("Ventaja (se ve aquí)", "La vista usa el mismo contrato para las tres acciones. Cada comando guarda lo necesario para deshacer. El botón Deshacer último actúa sobre el mismo historial del CRUD.", EXITO, null));
            explicaciones.add(Box.createVerticalStrut(16));
            explicaciones.add(explicacion("Desventaja (se ve aquí)", "Cada operación requiere una clase adicional. Actualizar y eliminar conservan copias completas, que ocupan memoria. El historial se pierde al cerrar la aplicación.", ERROR, lblDatosCommand));
        } else {
            explicaciones.add(explicacion("Qué hace", "State representa Aprobado y NoAprobado como clases. Al cambiar las notas, Estudiante calcula el promedio y delega en su estado la transición y el resultado académico.", PRIMARIO, null));
            explicaciones.add(Box.createVerticalStrut(16));
            explicaciones.add(explicacion("Ventaja (se ve aquí)", "El resultado permanece coherente con las notas y no se edita manualmente. La misma entidad pasa de NoAprobado a Aprobado al alcanzar 14.00, y vuelve a NoAprobado al bajar del mínimo.", EXITO, null));
            explicaciones.add(Box.createVerticalStrut(16));
            explicaciones.add(explicacion("Desventaja (se ve aquí)", "Una regla con dos resultados necesita un contrato y dos clases concretas. Agregar otro estado exige definir sus transiciones. El resultado se decide sobre el promedio redondeado a dos decimales.", ERROR, lblDatosState));
        }
        explicaciones.add(Box.createVerticalGlue());
        JScrollPane scroll = scrollSinBorde(explicaciones); scroll.setPreferredSize(new Dimension(365, 0)); pagina.add(scroll, BorderLayout.EAST); return pagina;
    }
    private JComponent columnaDemostracion(String titulo, JTextArea area, Color color) {
        JPanel panel = new JPanel(new BorderLayout(0, 8)); panel.setOpaque(false);
        JLabel etiqueta = new JLabel(titulo); etiqueta.setFont(new Font("Consolas", Font.BOLD, 12)); etiqueta.setForeground(color);
        panel.add(etiqueta, BorderLayout.NORTH); JScrollPane scroll = new JScrollPane(area); scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        panel.add(scroll, BorderLayout.CENTER); return panel;
    }
    private JPanel explicacion(String titulo, String texto, Color color, JLabel resumen) {
        JPanel panel = tarjeta(); panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color, 2, true), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JLabel cab = tituloSeccion(titulo); cab.setForeground(color); panel.add(cab); panel.add(Box.createVerticalStrut(8));
        JLabel contenido = new JLabel("<html><body style='width:236px'>" + texto + "</body></html>");
        contenido.setFont(FUENTE); contenido.setForeground(TEXTO); contenido.setAlignmentX(Component.LEFT_ALIGNMENT); panel.add(contenido);
        if (resumen != null) { panel.add(Box.createVerticalStrut(12)); resumen.setForeground(color); resumen.setAlignmentX(Component.LEFT_ALIGNMENT); panel.add(resumen); }
        panel.setAlignmentX(Component.LEFT_ALIGNMENT); terminarTarjeta(panel); return panel;
    }
    private void actualizarDemostraciones() {
        List<String> historial = invocador.verHistorial(); StringBuilder pendientes = new StringBuilder();
        for (int i = historial.size() - 1; i >= 0; i--) pendientes.append(historial.size() - i).append(". ").append(historial.get(i)).append("\n\n");
        areaHistorial.setText(pendientes.length() == 0 ? "Sin comandos pendientes de deshacer." : pendientes.toString());
        StringBuilder ejecuciones = new StringBuilder();
        for (String[] t : trazas) if (t[0].equals("Command")) ejecuciones.append(t[1]).append("\n\n");
        areaEjecuciones.setText(ejecuciones.length() == 0 ? "Registre, actualice o elimine un estudiante en el CRUD." : ejecuciones.toString());
        StringBuilder aprobados = new StringBuilder(), noAprobados = new StringBuilder(); int a = 0, n = 0;
        for (Estudiante e : control.listarTodos()) {
            String linea = e.getId() + "  " + e.getApellidos() + " " + e.getNombres() + "\nPromedio: " + e.getPromedio() + " · Estado: " + e.getEstado().getClass().getSimpleName() + "\n\n";
            if (e.estaAprobado()) { aprobados.append(++a).append(". ").append(linea); }
            else { noAprobados.append(++n).append(". ").append(linea); }
        }
        areaAprobados.setText(a == 0 ? "Sin estudiantes aprobados." : aprobados.toString());
        areaNoAprobados.setText(n == 0 ? "Sin estudiantes no aprobados." : noAprobados.toString());
        lblDatosCommand.setText(historial.size() + " pendientes / " + comandosEjecutados + " ejecutados");
        lblDatosState.setText(a + " aprobados / " + n + " no aprobados / " + transiciones + " cambios");
        for (JTextArea area : new JTextArea[]{areaHistorial, areaEjecuciones, areaAprobados, areaNoAprobados}) area.setCaretPosition(0);
    }
    private static JTextArea area(String nombre, Color fondo) {
        JTextArea area = new JTextArea(); area.setName(nombre); area.setEditable(false); area.setLineWrap(true); area.setWrapStyleWord(true);
        area.setFont(new Font("Consolas", Font.PLAIN, 12)); area.setForeground(TEXTO); area.setBackground(fondo);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); return area;
    }
    private static Color colorVista(String vista) {
        return vista.equalsIgnoreCase("Command") ? PRIMARIO : vista.equalsIgnoreCase("State") ? EXITO
                : vista.equalsIgnoreCase("Reporte") ? NARANJA : vista.equalsIgnoreCase("Control") ? new Color(0x727B8B) : TEXTO;
    }
    private static JPanel vertical() {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); return p;
    }
    private static JScrollPane scrollSinBorde(Component contenido) {
        JScrollPane scroll = new JScrollPane(contenido); scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false); scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18); return scroll;
    }
    private static JPanel grupoCampo(String nombre, JTextField campo) {
        JPanel p = vertical(); agregarCampo(p, nombre, campo); return p;
    }
    private static void agregarCampo(JPanel p, String nombre, JTextField campo) {
        JLabel label = new JLabel(nombre); label.setFont(new Font("Segoe UI", Font.BOLD, 12)); label.setForeground(TEXTO_SUAVE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT); label.setLabelFor(campo); p.add(label); p.add(Box.createVerticalStrut(5)); p.add(campo);
    }
    static JPanel tarjeta() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TARJETA); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(BORDE); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18); g2.dispose();
            }
        };
        p.setOpaque(false); p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20)); return p;
    }
    private static JPanel tarjetaPatron(String nombre, String descripcion, Color color, JLabel estado) {
        JPanel p = tarjeta(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JPanel cab = new JPanel(new BorderLayout(5, 0)); cab.setOpaque(false); cab.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel titulo = tituloSeccion(nombre); titulo.setForeground(color); cab.add(titulo, BorderLayout.WEST); cab.add(estado, BorderLayout.EAST);
        p.add(cab); p.add(ayuda(descripcion)); p.add(Box.createVerticalStrut(12)); return p;
    }
    private static void contenidoPatron(JPanel panel, String etiqueta, JLabel valor) {
        JLabel l = new JLabel(etiqueta); l.setFont(new Font("Segoe UI", Font.BOLD, 11)); l.setForeground(TEXTO_SUAVE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT); valor.setAlignmentX(Component.LEFT_ALIGNMENT); valor.setToolTipText("Se actualiza al operar el CRUD");
        panel.add(l); panel.add(Box.createVerticalStrut(4)); panel.add(valor); panel.add(Box.createVerticalStrut(10));
    }
    private static void terminarTarjeta(JPanel p) { p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height)); }
    private static JLabel dato(String texto) {
        JLabel l = new JLabel(texto); l.setFont(new Font("Consolas", Font.PLAIN, 12)); l.setForeground(TEXTO);
        l.setMinimumSize(new Dimension(0, 18)); l.setPreferredSize(new Dimension(285, 18));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18)); return l;
    }
    private static JLabel estado(String texto, Color color) {
        JLabel l = new JLabel(texto); l.setFont(new Font("Segoe UI", Font.BOLD, 10)); l.setForeground(color); return l;
    }
    static JLabel tituloSeccion(String texto) {
        JLabel l = new JLabel(texto); l.setFont(new Font("Segoe UI", Font.BOLD, 16)); l.setForeground(TEXTO); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }
    static JLabel ayuda(String texto) {
        JLabel l = new JLabel("<html>" + texto + "</html>"); l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(TEXTO_SUAVE); l.setAlignmentX(Component.LEFT_ALIGNMENT); l.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0)); return l;
    }
    private static JTextField campo(String nombre) {
        JTextField t = new JTextField(); t.setName(nombre); t.setFont(FUENTE); t.setForeground(TEXTO); t.setBackground(new Color(0xF7F8FC));
        t.setAlignmentX(Component.LEFT_ALIGNMENT); t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34)); t.setPreferredSize(new Dimension(180, 34));
        Border borde = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(5, 9, 5, 9)); t.setBorder(borde); return t;
    }
    static JButton boton(String texto, Color fondo, Color letra, Runnable accion) {
        JButton b = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? getBackground().darker() : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12); g2.dispose(); super.paintComponent(g);
            }
        };
        b.setUI(new BasicButtonUI()); b.setFont(FUENTE_NEGRITA); b.setBackground(fondo); b.setForeground(letra);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setFocusPainted(false); b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e -> accion.run()); return b;
    }
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignorada) { }
        SwingUtilities.invokeLater(() -> new CRUDEstudiantesGUI().setVisible(true));
    }
}

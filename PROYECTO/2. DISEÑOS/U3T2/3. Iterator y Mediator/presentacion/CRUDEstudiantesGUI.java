package U2TI1.presentacion;

import U2TI1.logica.ControlEstudiante;
import U2TI1.logica.iterator.IteradorEstudiante;
import U2TI1.logica.mediator.Colega;
import U2TI1.logica.mediator.ColegaAuditoria;
import U2TI1.logica.mediator.ColegaNotificacion;
import U2TI1.logica.mediator.ColegaVista;
import U2TI1.logica.mediator.MediadorEstudiante;
import U2TI1.modelo.Estudiante;
import U2TI1.pdf.GeneradorReportePDF;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CAPA: Presentacion
 * Interfaz del CRUD con el mismo estilo de U2T2, adaptada a los patrones
 * Iterator y Mediator. Incluye una pestana Reporte (en lugar de Command).
 *  - Iterator: recorre la coleccion (todos / aprobados) sin exponer la lista.
 *  - Mediator: el control habla con el mediador y los colegas reciben los avisos.
 *  - Reporte: vista previa y exportacion a PDF.
 */
public class CRUDEstudiantesGUI extends JFrame {

    // ---------------- Paleta ----------------
    private static final Color FONDO = new Color(0xF2F4F8);
    private static final Color TARJETA = Color.WHITE;
    private static final Color BORDE = new Color(0xE2E6EE);
    private static final Color TEXTO = new Color(0x18202F);
    private static final Color TEXTO_SUAVE = new Color(0x6A7386);
    private static final Color CAMPO = new Color(0xF7F8FB);
    private static final Color CAMPO_FIJO = new Color(0xEEF1F6);
    private static final Color EXITO = new Color(0x159A5B);
    private static final Color ERROR = new Color(0xD8434B);
    private static final Color C_ITERATOR = new Color(0x5B5BF0);
    private static final Color C_MEDIATOR = new Color(0x0F9F7A);
    private static final Color C_REPORTE = new Color(0xE08A00);
    private static final Color C_SISTEMA = new Color(0x6A7386);

    private static final String FAMILIA = elegirFuente();
    private static final Font F_NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    private static final Font F_NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    private static final Font F_PEQUENA = new Font(FAMILIA, Font.PLAIN, 11);
    private static final Font F_TITULO = new Font(FAMILIA, Font.BOLD, 15);
    private static final Font F_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    // ---------------- Logica y patrones ----------------
    private final MediadorEstudiante mediador = new MediadorEstudiante();
    private final ControlEstudiante control = new ControlEstudiante(mediador);
    private final ColegaAuditoria auditoria;
    private final ColegaNotificacion notificacion;
    private final ColegaVista vista;

    // ---------------- Formulario ----------------
    private final JTextField txtId = campo("L00434011 (L + 8 digitos)");
    private final JTextField txtApellidos = campo("Apellidos");
    private final JTextField txtNombres = campo("Nombres");
    private final JTextField txtEmail = campo("usuario@espe.edu.ec o usuario@gmail.com");
    private final JTextField txtP1 = campo("Nota 1 (0-20)");
    private final JTextField txtP2 = campo("Nota 2 (0-20)");
    private final JTextField txtP3 = campo("Nota 3 (0-20)");
    private final JTextField txtPromedio = campo("Calculado: no editable");
    private final JTextField txtResultado = campo("Calculado: no editable");

    // ---------------- Tabla principal ----------------
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Apellidos", "Nombres", "Email", "P1", "P2", "P3", "Prom.", "Resultado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JLabel lblEstado = new JLabel("Listo. Registre un estudiante.");
    private final JLabel lblContador = new JLabel("0 estudiantes");
    private static final int FILTRO_TODOS = 0;
    private static final int FILTRO_APROBADOS = 1;
    private static final int FILTRO_REPROBADOS = 2;
    private int filtroActual = FILTRO_TODOS;

    // ---------------- Tarjetas por patron (columna derecha) ----------------
    private final TarjetaPatron tarjetaIterator = new TarjetaPatron("ITERATOR", "Recorre sin exponer la lista", C_ITERATOR);
    private final TarjetaPatron tarjetaMediator = new TarjetaPatron("MEDIATOR", "Los colegas se avisan por el mediador", C_MEDIATOR);
    private final TarjetaPatron tarjetaReporte = new TarjetaPatron("REPORTE", "Exportacion a PDF", C_REPORTE);
    private final JLabel lblIterAccion = valor("Sin recorridos");
    private final JLabel lblIterTotal = valor("0");
    private final JLabel lblMsg = valor("Sin mensajes");
    private final JLabel lblAvisos = valor("0 avisos");
    private final Chip chipAuditoria = new Chip("Auditoria");
    private final Chip chipNotificacion = new Chip("Notificacion");
    private final Chip chipVista = new Chip("Vista");
    private final JLabel lblReporte = valor("Sin generar");

    // ---------------- Traza de patrones ----------------
    private final DefaultListModel<Traza> modeloTraza = new DefaultListModel<>();
    private final JList<Traza> listaTraza = new JList<>(modeloTraza);
    private int paso = 0;

    // ---------------- Pestanas ----------------
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private final List<JButton> botonesPestana = new ArrayList<>();

    // ---------------- Tab Iterator ----------------
    private final DefaultListModel<String> modeloTodos = new DefaultListModel<>();
    private final DefaultListModel<String> modeloAprobados = new DefaultListModel<>();
    private final DefaultListModel<String> modeloReprobados = new DefaultListModel<>();
    private final JLabel lblIteratorDato = valor("Recorridos: 0");

    // ---------------- Tab Mediator ----------------
    private final DefaultListModel<String> recibidosAuditoria = new DefaultListModel<>();
    private final DefaultListModel<String> recibidosNotificacion = new DefaultListModel<>();
    private final DefaultListModel<String> recibidosVista = new DefaultListModel<>();
    private final JLabel lblMediatorDato = valor("Mensajes repartidos: 0");

    // ---------------- Tab Reporte ----------------
    private final DefaultTableModel modeloReporte = new DefaultTableModel(
            new Object[]{"ID", "Apellidos y Nombres", "Email", "P1", "P2", "P3", "Prom.", "Resultado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JLabel lblRepTotal = valor("0");
    private final JLabel lblRepAprob = valor("0");
    private final JLabel lblRepNoAprob = valor("0");
    private final JLabel lblRepProm = valor("-");
    private final JLabel lblReporteDato = valor("Sin generar");
    private int contadorPrueba = 0;

    public CRUDEstudiantesGUI() {
        super("CRUD Estudiantes U2TI1 - Iterator y Mediator");

        // Mediator: cada colega se registra solo en el mediador.
        // Los envolvemos para que la interfaz encienda el chip y trace cada aviso.
        auditoria = new ColegaAuditoria(mediador) {
            @Override
            public void recibir(String tipo, Estudiante e, String mensaje) {
                super.recibir(tipo, e, mensaje);
                recibidosAuditoria.add(0, tipo + "  " + e.getNombreCompleto());
                registrarRecepcion(chipAuditoria, "Auditoria", tipo);
            }
        };
        notificacion = new ColegaNotificacion(mediador) {
            @Override
            public void recibir(String tipo, Estudiante e, String mensaje) {
                super.recibir(tipo, e, mensaje);
                recibidosNotificacion.add(0, tipo + "  " + e.getNombreCompleto());
                registrarRecepcion(chipNotificacion, "Notificacion", tipo);
            }
        };
        vista = new ColegaVista(mediador, CRUDEstudiantesGUI.this::refrescarTabla) {
            @Override
            public void recibir(String tipo, Estudiante e, String mensaje) {
                super.recibir(tipo, e, mensaje);  // dispara el refresco de la tabla con Iterator
                recibidosVista.add(0, tipo + "  " + e.getNombreCompleto());
                registrarRecepcion(chipVista, "Vista", tipo);
                trazar(C_ITERATOR, "ITERATOR", "crearIterador(): " + control.contar() + " estudiantes en la tabla");
            }
        };

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1360, 800));

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 18, 10, 18));
        cuerpo.add(crearFormulario(), BorderLayout.WEST);
        cuerpo.add(crearCentro(), BorderLayout.CENTER);
        cuerpo.add(crearPanelPatrones(), BorderLayout.EAST);

        contenedor.setOpaque(false);
        contenedor.add(cuerpo, "CRUD");
        contenedor.add(crearPestanaIterator(), "ITERATOR");
        contenedor.add(crearPestanaMediator(), "MEDIATOR");
        contenedor.add(crearPestanaReporte(), "REPORTE");

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(crearBarraPestanas(), BorderLayout.NORTH);
        centro.add(contenedor, BorderLayout.CENTER);

        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);
        setContentPane(raiz);

        configurarCalculoEnVivo();
        refrescarTabla();
        refrescarPreviewReporte();
        refrescarMediator();
        trazar(C_SISTEMA, "INICIO", "Mediador con 3 colegas: Auditoria, Notificacion y Vista");
    }

    // ============================================================
    //  Encabezado y estructura
    // ============================================================
    private JComponent crearEncabezado() {
        JPanel barra = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x161B33), getWidth(), 0, new Color(0x2B2F6B)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        barra.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Gestion de Estudiantes");
        titulo.setFont(new Font(FAMILIA, Font.BOLD, 21));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("CRUD con notas y patrones de comportamiento (Iterator y Mediator)");
        sub.setFont(F_NORMAL);
        sub.setForeground(new Color(0xB8BEE0));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(sub);

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        leyenda.setOpaque(false);
        leyenda.add(pastilla("Iterator", C_ITERATOR));
        leyenda.add(pastilla("Mediator", C_MEDIATOR));
        leyenda.add(pastilla("Reporte", C_REPORTE));

        barra.add(textos, BorderLayout.WEST);
        barra.add(leyenda, BorderLayout.EAST);
        return barra;
    }

    private JComponent crearFormulario() {
        Tarjeta t = new Tarjeta();
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setPreferredSize(new Dimension(300, 0));

        t.add(tituloSeccion("Datos del estudiante"));
        t.add(Box.createVerticalStrut(4));
        t.add(textoAyuda("Los campos con * son obligatorios"));
        t.add(Box.createVerticalStrut(10));

        t.add(etiqueta("ID *"));
        t.add(txtId);
        t.add(Box.createVerticalStrut(6));
        t.add(etiqueta("Apellidos *"));
        t.add(txtApellidos);
        t.add(Box.createVerticalStrut(6));
        t.add(etiqueta("Nombres *"));
        t.add(txtNombres);
        t.add(Box.createVerticalStrut(6));
        t.add(etiqueta("Email *"));
        t.add(txtEmail);
        t.add(Box.createVerticalStrut(6));

        JPanel notas = new JPanel(new GridLayout(1, 3, 6, 0));
        notas.setOpaque(false);
        notas.setAlignmentX(Component.LEFT_ALIGNMENT);
        notas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        notas.add(columnaCampo("P1 *", txtP1));
        notas.add(columnaCampo("P2 *", txtP2));
        notas.add(columnaCampo("P3 *", txtP3));
        t.add(notas);
        t.add(Box.createVerticalStrut(6));

        t.add(etiqueta("Promedio (calculado)"));
        t.add(txtPromedio);
        t.add(Box.createVerticalStrut(6));
        t.add(etiqueta("Resultado (calculado)"));
        t.add(txtResultado);
        txtPromedio.setEditable(false);
        txtResultado.setEditable(false);
        txtPromedio.setBackground(CAMPO_FIJO);
        txtResultado.setBackground(CAMPO_FIJO);

        t.add(Box.createVerticalStrut(14));
        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        botones.add(boton("Registrar", C_ITERATOR, Color.WHITE, e -> registrar()));
        botones.add(boton("Actualizar", new Color(0xECEDFD), C_ITERATOR, e -> actualizar()));
        botones.add(boton("Eliminar", new Color(0xFDECEE), ERROR, e -> eliminar()));
        botones.add(boton("Limpiar", new Color(0xEEF1F6), TEXTO, e -> limpiarFormulario()));
        t.add(botones);

        t.add(Box.createVerticalStrut(14));
        t.add(tituloSeccion("Reglas"));
        t.add(Box.createVerticalStrut(4));
        t.add(textoAyuda("ID formato ESPE: L + 8 digitos (ej. L00434011)."));
        t.add(textoAyuda("Email valido: usuario@espe.edu.ec, @gmail.com, etc."));
        t.add(textoAyuda("Notas entre 0 y 20; promedio con 2 decimales."));
        t.add(textoAyuda("Aprobado si el promedio es >= 14."));
        t.add(Box.createVerticalGlue());
        return t;
    }

    private JComponent columnaCampo(String titulo, JTextField campo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(etiqueta(titulo));
        p.add(campo);
        return p;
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

        // Toolbar del Iterator: la tabla se llena recorriendo la coleccion.
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toolbar.setOpaque(false);
        toolbar.add(boton("Todos", new Color(0xECEDFD), C_ITERATOR, e -> alternarRecorrido(FILTRO_TODOS)));
        toolbar.add(boton("Aprobados", new Color(0xE3F6EF), C_ITERATOR, e -> alternarRecorrido(FILTRO_APROBADOS)));
        toolbar.add(boton("Reprobados", new Color(0xFDE9EC), C_ITERATOR, e -> alternarRecorrido(FILTRO_REPROBADOS)));
        JLabel lblTool = new JLabel("Filtro con IteradorConcreto, IteradorAprobados o IteradorReprobados.");
        lblTool.setFont(F_PEQUENA);
        lblTool.setForeground(TEXTO_SUAVE);
        toolbar.add(lblTool);

        JPanel arriba = new JPanel(new BorderLayout(0, 8));
        arriba.setOpaque(false);
        arriba.add(cabecera, BorderLayout.NORTH);
        arriba.add(toolbar, BorderLayout.SOUTH);

        estilizarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(TARJETA);
        scroll.getVerticalScrollBar().setUI(new BarraFina());
        t.add(arriba, BorderLayout.NORTH);
        t.add(scroll, BorderLayout.CENTER);

        Tarjeta traza = new Tarjeta();
        traza.setLayout(new BorderLayout(0, 8));
        traza.setPreferredSize(new Dimension(0, 250));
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
        columna.setPreferredSize(new Dimension(360, 0));

        // ---- Iterator
        tarjetaIterator.contenido.add(fila("Ultimo recorrido", lblIterAccion));
        tarjetaIterator.contenido.add(fila("Recorridos", lblIterTotal));
        tarjetaIterator.contenido.add(Box.createVerticalStrut(6));
        JPanel botonesIter = new JPanel(new GridLayout(1, 3, 6, 0));
        botonesIter.setOpaque(false);
        botonesIter.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonesIter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        botonesIter.add(boton("Todos", new Color(0xECEDFD), C_ITERATOR, e -> alternarRecorrido(FILTRO_TODOS)));
        botonesIter.add(boton("Aprobados", new Color(0xE3F6EF), C_ITERATOR, e -> alternarRecorrido(FILTRO_APROBADOS)));
        botonesIter.add(boton("Reprobados", new Color(0xFDE9EC), C_ITERATOR, e -> alternarRecorrido(FILTRO_REPROBADOS)));
        tarjetaIterator.contenido.add(botonesIter);

        // ---- Mediator
        tarjetaMediator.contenido.add(fila("Ultimo mensaje", lblMsg));
        tarjetaMediator.contenido.add(fila("Entregas", lblAvisos));
        tarjetaMediator.contenido.add(Box.createVerticalStrut(4));
        tarjetaMediator.contenido.add(etiqueta("Colegas (se encienden al recibir)"));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(chipAuditoria);
        chips.add(chipNotificacion);
        chips.add(chipVista);
        tarjetaMediator.contenido.add(chips);

        // ---- Reporte
        tarjetaReporte.contenido.add(fila("Ultimo reporte", lblReporte));
        tarjetaReporte.contenido.add(Box.createVerticalStrut(6));
        JButton btnPdf = boton("Generar reporte PDF", C_REPORTE, Color.WHITE, e -> generarPdf());
        btnPdf.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPdf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tarjetaReporte.contenido.add(btnPdf);

        columna.add(tarjetaIterator);
        columna.add(Box.createVerticalStrut(12));
        columna.add(tarjetaMediator);
        columna.add(Box.createVerticalStrut(12));
        columna.add(tarjetaReporte);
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
        String[][] pestanas = {{"CRUD completo", "CRUD"}, {"Iterator", "ITERATOR"},
                {"Mediator", "MEDIATOR"}, {"Reporte", "REPORTE"}};
        Color[] colores = {TEXTO, C_ITERATOR, C_MEDIATOR, C_REPORTE};
        for (int i = 0; i < pestanas.length; i++) {
            final String clave = pestanas[i][1];
            final Color color = colores[i];
            JButton b = boton(pestanas[i][0], Color.WHITE, color, e -> mostrarPestana(clave));
            b.putClientProperty("color", color);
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
        if ("REPORTE".equals(clave)) {
            refrescarPreviewReporte();
        }
    }

    private void mostrarPestanaVisual(String clave) {
        for (JButton b : botonesPestana) {
            boolean activa = clave.equals(b.getClientProperty("clave"));
            Color c = (Color) b.getClientProperty("color");
            b.setBackground(activa ? c : Color.WHITE);
            b.setForeground(activa ? Color.WHITE : c);
        }
    }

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

    // ---------- Pestana Iterator ----------
    private JComponent crearPestanaIterator() {
        Tarjeta demo = new Tarjeta();
        demo.setLayout(new BorderLayout(0, 12));
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(tituloSeccion("La misma coleccion, tres recorridos"), BorderLayout.WEST);
        cab.add(boton("Recorrer la coleccion", new Color(0xECEDFD), C_ITERATOR, e -> recorrerIteradores()), BorderLayout.EAST);

        modeloTodos.clear();
        modeloAprobados.clear();
        modeloReprobados.clear();
        JPanel columnas = new JPanel(new GridLayout(1, 3, 12, 0));
        columnas.setOpaque(false);
        columnas.add(columnaRecorrido("IteradorConcreto (todos)", modeloTodos, new Color(0xECEDFD), new Color(0xDCDDFB)));
        columnas.add(columnaRecorrido("IteradorAprobados (aprobados)", modeloAprobados, new Color(0xE3F6EF), new Color(0xCDEBDF)));
        columnas.add(columnaRecorrido("IteradorReprobados (reprobados)", modeloReprobados, new Color(0xFDE9EC), new Color(0xF6CFD7)));

        demo.add(cab, BorderLayout.NORTH);
        demo.add(columnas, BorderLayout.CENTER);
        demo.add(textoAyuda("HaySiguiente()/Siguiente(): el cliente nunca ve la lista interna del repositorio."), BorderLayout.SOUTH);

        return pestana(demo, C_ITERATOR,
                "Iterator entrega un objeto que recorre la coleccion uno por uno. El cliente solo usa el contrato <i>IteradorEstudiante</i> y no conoce la lista ni sus indices.",
                "Mismo contrato, tres algoritmos. Aqui se recorre la misma coleccion completa, solo los aprobados y solo los reprobados con <b>crearIterador()</b>, <b>crearIteradorAprobados()</b> y <b>crearIteradorReprobados()</b>.",
                "Cada recorrido nuevo es una clase nueva y el iterador trabaja sobre una copia: si la coleccion cambia mientras se recorre, la copia puede quedar desactualizada.",
                lblIteratorDato);
    }

    private JComponent columnaRecorrido(String titulo, DefaultListModel<String> modelo, Color fondo, Color borde) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setOpaque(false);
        JLabel n = new JLabel(titulo);
        n.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        n.setForeground(C_ITERATOR);
        JList<String> lista = new JList<>(modelo);
        lista.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        lista.setBackground(fondo);
        lista.setFocusable(false);
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createLineBorder(borde));
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new BarraFina());
        col.add(n, BorderLayout.NORTH);
        col.add(sp, BorderLayout.CENTER);
        return col;
    }

    /** Iterator: recorre la coleccion con los tres iteradores concretos a la vez. */
    private void recorrerIteradores() {
        iniciarAccion("Recorrer la coleccion (Iterator)");
        tarjetaIterator.activar();
        modeloTodos.clear();
        modeloAprobados.clear();
        modeloReprobados.clear();

        IteradorEstudiante todos = control.crearIterador();
        int i = 1;
        while (todos.haySiguiente()) {
            Estudiante e = todos.siguiente();
            modeloTodos.addElement(i++ + ". " + e.getId() + "  " + e.getNombreCompleto()
                    + "  (" + e.getPromedioFormateado() + ")");
        }
        if (i == 1) modeloTodos.addElement("(sin estudiantes)");

        IteradorEstudiante aprobados = control.crearIteradorAprobados();
        int j = 1;
        while (aprobados.haySiguiente()) {
            Estudiante e = aprobados.siguiente();
            modeloAprobados.addElement(j++ + ". " + e.getNombreCompleto()
                    + "  (" + e.getPromedioFormateado() + ")");
        }
        if (j == 1) modeloAprobados.addElement("(sin aprobados)");

        IteradorEstudiante reprobados = control.crearIteradorReprobados();
        int k = 1;
        while (reprobados.haySiguiente()) {
            Estudiante e = reprobados.siguiente();
            modeloReprobados.addElement(k++ + ". " + e.getNombreCompleto()
                    + "  (" + e.getPromedioFormateado() + ")");
        }
        if (k == 1) modeloReprobados.addElement("(sin reprobados)");

        trazar(C_ITERATOR, "ITERATOR", "crearIterador() recorrio " + (i - 1) + " estudiante(s)");
        trazar(C_ITERATOR, "ITERATOR", "crearIteradorAprobados() recorrio " + (j - 1) + " aprobado(s)");
        trazar(C_ITERATOR, "ITERATOR", "crearIteradorReprobados() recorrio " + (k - 1) + " reprobado(s)");
        lblIteratorDato.setText("Recorridos: " + (i - 1) + " total / " + (j - 1) + " aprobados / " + (k - 1) + " reprobados");
        lblIterAccion.setText("Todos + Aprobados + Reprobados");
        lblIterTotal.setText(String.valueOf((i - 1) + (j - 1) + (k - 1)));
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Iterator: " + (i - 1) + " en total, " + (j - 1) + " aprobados, " + (k - 1) + " reprobados.");
    }

    // ---------- Pestana Mediator ----------
    private JComponent crearPestanaMediator() {
        Tarjeta demo = new Tarjeta();
        demo.setLayout(new BorderLayout(0, 12));
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(tituloSeccion("Colegas registrados en el mediador"), BorderLayout.WEST);
        cab.add(boton("Registrar estudiante de prueba", new Color(0xE3F6EF), C_MEDIATOR, e -> registrarPrueba()), BorderLayout.EAST);

        JPanel columnas = new JPanel(new GridLayout(1, 3, 12, 0));
        columnas.setOpaque(false);
        columnas.add(columnaColega("Auditoria", "Guarda la bitacora", recibidosAuditoria));
        columnas.add(columnaColega("Notificacion", "Imprime el aviso en consola", recibidosNotificacion));
        columnas.add(columnaColega("Vista", "Refresca la tabla del CRUD", recibidosVista));

        demo.add(cab, BorderLayout.NORTH);
        demo.add(columnas, BorderLayout.CENTER);
        demo.add(textoAyuda("El control no conoce a los colegas: solo habla con el mediador."), BorderLayout.SOUTH);

        return pestana(demo, C_MEDIATOR,
                "El control envia cada cambio al mediador y el mediador reparte el mensaje a los colegas. Ningun colega conoce a los demas.",
                "Se agrega o cambia un colega <b>sin tocar el control</b>. Aqui se ve como cada cambio llega a Auditoria, Notificacion y Vista por igual.",
                "El mediador puede volverse un punto central complejo; si no reenvia un mensaje, nadie lo recibe y el control no lo nota. Mensajes repartidos:",
                lblMediatorDato);
    }

    private JComponent columnaColega(String nombre, String rol, DefaultListModel<String> recibidos) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setOpaque(false);
        JLabel n = new JLabel(nombre);
        n.setFont(new Font(FAMILIA, Font.BOLD, 14));
        n.setForeground(C_MEDIATOR);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(n, BorderLayout.NORTH);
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

    // ---------- Pestana Reporte ----------
    private JComponent crearPestanaReporte() {
        Tarjeta demo = new Tarjeta();
        demo.setLayout(new BorderLayout(0, 12));

        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(tituloSeccion("Vista previa del reporte"), BorderLayout.WEST);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(boton("Actualizar vista previa", new Color(0xFFF4E0), C_REPORTE, e -> refrescarPreviewReporte()));
        acciones.add(boton("Generar y guardar PDF", C_REPORTE, Color.WHITE, e -> generarPdf()));
        cab.add(acciones, BorderLayout.EAST);

        JPanel resumen = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        resumen.setOpaque(false);
        resumen.add(resumen("Total", lblRepTotal));
        resumen.add(resumen("Aprobados", lblRepAprob));
        resumen.add(resumen("No aprobados", lblRepNoAprob));
        resumen.add(resumen("Promedio general", lblRepProm));

        JPanel arriba = new JPanel(new BorderLayout(0, 6));
        arriba.setOpaque(false);
        arriba.add(cab, BorderLayout.NORTH);
        arriba.add(resumen, BorderLayout.SOUTH);

        JTable t = new JTable(modeloReporte);
        estilizarTablaSimple(t, C_REPORTE);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getViewport().setBackground(TARJETA);
        sp.getVerticalScrollBar().setUI(new BarraFina());

        demo.add(arriba, BorderLayout.NORTH);
        demo.add(sp, BorderLayout.CENTER);
        demo.add(textoAyuda("El PDF incluye titulo, resumen, tabla de notas y paginacion."), BorderLayout.SOUTH);

        return pestana(demo, C_REPORTE,
                "El reporte arma un documento PDF con la lista de estudiantes, sus notas, promedio y resultado. Se puede guardar en cualquier carpeta.",
                "Reutiliza el modelo y la coleccion (recorrida con <b>Iterator</b>) sin depender de la interfaz. Un clic genera el PDF listo para entregar.",
                "Los datos son una foto del momento (si cambias notas hay que regenerar) y con muchos estudiantes el PDF crece en paginas.",
                lblReporteDato);
    }

    private JPanel resumen(String titulo, JLabel valor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font(FAMILIA, Font.BOLD, 10));
        t.setForeground(TEXTO_SUAVE);
        p.add(t);
        p.add(valor);
        return p;
    }

    // ============================================================
    //  Acciones del CRUD
    // ============================================================
    private void registrar() {
        Double p1 = leerNota(txtP1, "P1");
        Double p2 = leerNota(txtP2, "P2");
        Double p3 = leerNota(txtP3, "P3");
        if (p1 == null || p2 == null || p3 == null) return;

        iniciarAccion("Registrar estudiante");
        tarjetaMediator.activar();
        trazar(C_SISTEMA, "CONTROL", "ControlEstudiante.agregarEstudiante(): valida y guarda");
        String r = control.agregarEstudiante(txtId.getText(), txtApellidos.getText(), txtNombres.getText(),
                txtEmail.getText(), p1, p2, p3);
        mostrarResultado(r);
        if (!esError(r)) limpiarFormulario();
    }

    private void actualizar() {
        Double p1 = leerNota(txtP1, "P1");
        Double p2 = leerNota(txtP2, "P2");
        Double p3 = leerNota(txtP3, "P3");
        if (p1 == null || p2 == null || p3 == null) return;

        iniciarAccion("Actualizar estudiante");
        tarjetaMediator.activar();
        trazar(C_SISTEMA, "CONTROL", "ControlEstudiante.actualizarEstudiante(): valida y actualiza");
        String r = control.actualizarEstudiante(txtId.getText(), txtApellidos.getText(), txtNombres.getText(),
                txtEmail.getText(), p1, p2, p3);
        mostrarResultado(r);
        if (!esError(r)) limpiarFormulario();
    }

    private void eliminar() {
        iniciarAccion("Eliminar estudiante");
        tarjetaMediator.activar();
        trazar(C_SISTEMA, "CONTROL", "ControlEstudiante.eliminarEstudiante()");
        String r = control.eliminarEstudiante(txtId.getText());
        mostrarResultado(r);
        if (!esError(r)) limpiarFormulario();
    }

    private void limpiarFormulario() {
        for (JTextField c : new JTextField[]{txtId, txtApellidos, txtNombres, txtEmail, txtP1, txtP2, txtP3,
                txtPromedio, txtResultado}) {
            c.setText("");
        }
        txtId.setEditable(true);
        txtId.setBackground(CAMPO);
        tabla.clearSelection();
        actualizarCalculados();
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Listo para un nuevo registro.");
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        Estudiante e = control.buscarPorId(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        if (e == null) return;
        txtId.setText(e.getId());
        txtId.setEditable(false);
        txtId.setBackground(CAMPO_FIJO);
        txtApellidos.setText(e.getApellidos());
        txtNombres.setText(e.getNombres());
        txtEmail.setText(e.getEmail());
        txtP1.setText(Estudiante.formatearNota(e.getNotaP1()));
        txtP2.setText(Estudiante.formatearNota(e.getNotaP2()));
        txtP3.setText(Estudiante.formatearNota(e.getNotaP3()));
        actualizarCalculados();
    }

    private void alternarRecorrido(int filtro) {
        filtroActual = filtro;
        String iterador = filtro == FILTRO_APROBADOS ? "crearIteradorAprobados()"
                : filtro == FILTRO_REPROBADOS ? "crearIteradorReprobados()"
                : "crearIterador()";
        String nombreIterador = filtro == FILTRO_APROBADOS ? "IteradorAprobados"
                : filtro == FILTRO_REPROBADOS ? "IteradorReprobados"
                : "IteradorConcreto";
        String etiqueta = filtro == FILTRO_APROBADOS ? "Ver aprobados"
                : filtro == FILTRO_REPROBADOS ? "Ver reprobados"
                : "Ver todos";
        iniciarAccion(etiqueta + " (Iterator)");
        tarjetaIterator.activar();
        trazar(C_ITERATOR, "ITERATOR", iterador);
        refrescarTabla();
        lblIterAccion.setText(filtro == FILTRO_APROBADOS ? "Solo aprobados"
                : filtro == FILTRO_REPROBADOS ? "Solo reprobados"
                : "Todos");
        lblEstado.setForeground(TEXTO_SUAVE);
        lblEstado.setText("Tabla llenada con " + nombreIterador + ".");
    }

    private void registrarPrueba() {
        contadorPrueba++;
        iniciarAccion("Registrar (prueba)");
        tarjetaMediator.activar();
        trazar(C_SISTEMA, "CONTROL", "ControlEstudiante.agregarEstudiante(): valida y guarda");
        String id = String.format("L9%07d", contadorPrueba);
        String r = control.agregarEstudiante(id, "Prueba", "Estudiante " + contadorPrueba,
                "prueba" + contadorPrueba + "@espe.edu.ec",
                12 + (contadorPrueba % 9), 13 + (contadorPrueba % 7), 14 + (contadorPrueba % 6));
        mostrarResultado(r);
    }

    // ============================================================
    //  Reporte PDF
    // ============================================================
    private void generarPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte PDF");
        chooser.setSelectedFile(new File("reporte_estudiantes.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File destino = chooser.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getAbsolutePath() + ".pdf");
        }
        try {
            iniciarAccion("Generar reporte PDF");
            tarjetaReporte.activar();
            // El reporte se arma recorriendo la coleccion con Iterator.
            List<Estudiante> lista = new ArrayList<>();
            IteradorEstudiante it = control.crearIterador();
            while (it.haySiguiente()) lista.add(it.siguiente());
            trazar(C_REPORTE, "REPORTE", "GeneradorReportePDF.generar(" + lista.size() + " estudiantes)");
            GeneradorReportePDF.generar(destino, lista);
            lblReporte.setText(destino.getName());
            lblReporteDato.setText("Generado: " + destino.getName());
            lblEstado.setForeground(EXITO);
            lblEstado.setText("Reporte PDF generado: " + destino.getName());
            JOptionPane.showMessageDialog(this, "Reporte generado en:\n" + destino.getAbsolutePath(),
                    "PDF generado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            lblEstado.setForeground(ERROR);
            lblEstado.setText("Error al generar el PDF: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "No se pudo generar el PDF: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescarPreviewReporte() {
        modeloReporte.setRowCount(0);
        IteradorEstudiante it = control.crearIterador();
        int total = 0;
        int aprobados = 0;
        double suma = 0;
        while (it.haySiguiente()) {
            Estudiante e = it.siguiente();
            modeloReporte.addRow(new Object[]{
                    e.getId(), e.getNombreCompleto(), e.getEmail(),
                    Estudiante.formatearNota(e.getNotaP1()), Estudiante.formatearNota(e.getNotaP2()),
                    Estudiante.formatearNota(e.getNotaP3()), e.getPromedioFormateado(), e.getResultado()
            });
            total++;
            if (e.isAprobado()) aprobados++;
            suma += e.getPromedio();
        }
        lblRepTotal.setText(String.valueOf(total));
        lblRepAprob.setText(String.valueOf(aprobados));
        lblRepNoAprob.setText(String.valueOf(total - aprobados));
        lblRepProm.setText(total == 0 ? "-" : String.format(java.util.Locale.US, "%.2f", suma / total));
    }

    // ============================================================
    //  Mediator: recepcion en la vista
    // ============================================================
    private void registrarRecepcion(Chip chip, String colega, String tipo) {
        tarjetaMediator.activar();
        chip.encender();
        trazar(C_MEDIATOR, "MEDIATOR", "MediadorEstudiante.notificar() -> " + colega + ".recibir(" + tipo + ")");
        refrescarMediator();
        refrescarPreviewReporte();
    }

    private void refrescarMediator() {
        int total = auditoria.getRecibidos() + notificacion.getRecibidos() + vista.getRecibidos();
        lblMsg.setText(mediador.getUltimoMensaje());
        lblAvisos.setText(total + " avisos");
        lblMediatorDato.setText("Mensajes repartidos: " + total);
    }

    // ============================================================
    //  Calculo en vivo del promedio y resultado
    // ============================================================
    private void configurarCalculoEnVivo() {
        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarCalculados(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarCalculados(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarCalculados(); }
        };
        txtP1.getDocument().addDocumentListener(listener);
        txtP2.getDocument().addDocumentListener(listener);
        txtP3.getDocument().addDocumentListener(listener);
    }

    private void actualizarCalculados() {
        Double p1 = parse(txtP1.getText());
        Double p2 = parse(txtP2.getText());
        Double p3 = parse(txtP3.getText());
        if (p1 == null || p2 == null || p3 == null) {
            txtPromedio.setText("");
            txtResultado.setText("");
            return;
        }
        double promedio = Estudiante.redondear2((p1 + p2 + p3) / 3.0);
        txtPromedio.setText(String.format(java.util.Locale.US, "%.2f", promedio));
        txtResultado.setText(promedio >= Estudiante.NOTA_MINIMA_APROBACION ? "Aprobado" : "No aprobado");
    }

    // ============================================================
    //  Tabla
    // ============================================================
    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        // Iterator: la tabla se llena recorriendo, no copiando la lista directa.
        IteradorEstudiante it = filtroActual == FILTRO_APROBADOS ? control.crearIteradorAprobados()
                : filtroActual == FILTRO_REPROBADOS ? control.crearIteradorReprobados()
                : control.crearIterador();
        int n = 0;
        while (it.haySiguiente()) {
            Estudiante e = it.siguiente();
            modeloTabla.addRow(new Object[]{
                    e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
                    Estudiante.formatearNota(e.getNotaP1()), Estudiante.formatearNota(e.getNotaP2()),
                    Estudiante.formatearNota(e.getNotaP3()), e.getPromedioFormateado(), e.getResultado()
            });
            n++;
        }
        int total = control.contar();
        String etiquetaFiltro = filtroActual == FILTRO_APROBADOS ? n + " aprobados de "
                : filtroActual == FILTRO_REPROBADOS ? n + " reprobados de "
                : "";
        lblContador.setText(etiquetaFiltro
                + total + (total == 1 ? " estudiante" : " estudiantes"));
    }

    private void estilizarTabla() {
        tabla.setFont(F_NORMAL);
        tabla.setRowHeight(30);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xEEF0F5));
        tabla.setSelectionBackground(new Color(0xE6E7FD));
        tabla.setSelectionForeground(TEXTO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarSeleccion();
        });
        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 34));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setFont(new Font(FAMILIA, Font.BOLD, 12));
                l.setForeground(TEXTO_SUAVE);
                l.setBackground(new Color(0xF6F7FA));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                return l;
            }
        });
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!s) l.setBackground(r % 2 == 0 ? TARJETA : new Color(0xFAFBFD));
                l.setFont(c == 0 ? new Font(Font.MONOSPACED, Font.BOLD, 12) : F_NORMAL);
                l.setForeground(c == 0 ? C_ITERATOR : TEXTO);
                return l;
            }
        });
        int[] anchos = {120, 130, 130, 190, 55, 55, 55, 70, 100};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    private void estilizarTablaSimple(JTable t, Color color) {
        t.setFont(F_NORMAL);
        t.setRowHeight(28);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xEEF0F5));
        t.setFillsViewportHeight(true);
        t.setFocusable(false);
        t.setRowSelectionAllowed(false);
        JTableHeader cabecera = t.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 30));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, f, r, c);
                l.setFont(new Font(FAMILIA, Font.BOLD, 11));
                l.setForeground(TEXTO_SUAVE);
                l.setBackground(new Color(0xF6F7FA));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                l.setBackground(r % 2 == 0 ? TARJETA : new Color(0xFAFBFD));
                l.setFont(c == 0 ? new Font(Font.MONOSPACED, Font.BOLD, 11) : F_NORMAL);
                l.setForeground(c == 0 ? color : TEXTO);
                return l;
            }
        });
    }

    // ============================================================
    //  Traza y utilidades
    // ============================================================
    private void iniciarAccion(String accion) {
        tarjetaIterator.apagar();
        tarjetaMediator.apagar();
        tarjetaReporte.apagar();
        chipAuditoria.apagar();
        chipNotificacion.apagar();
        chipVista.apagar();
        paso = 0;
        modeloTraza.addElement(new Traza(null, accion, null, true));
    }

    private void trazar(Color color, String patron, String texto) {
        paso++;
        modeloTraza.addElement(new Traza(color, patron, texto, false));
        listaTraza.ensureIndexIsVisible(modeloTraza.size() - 1);
    }

    private static boolean esError(String mensaje) {
        return mensaje != null && mensaje.startsWith("Error");
    }

    private void mostrarResultado(String mensaje) {
        boolean error = esError(mensaje);
        lblEstado.setForeground(error ? ERROR : EXITO);
        lblEstado.setText(mensaje);
    }

    private Double leerNota(JTextField campo, String nombre) {
        Double valor = parse(campo.getText());
        if (valor == null) {
            mostrarResultado("Error: La nota " + nombre + " es obligatoria y debe ser un numero entre 0 y 20.");
            return null;
        }
        if (valor < 0 || valor > 20) {
            mostrarResultado("Error: La nota " + nombre + " debe estar entre 0 y 20.");
            return null;
        }
        return valor;
    }

    private static Double parse(String texto) {
        if (texto == null || texto.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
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
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        c.setPreferredSize(new Dimension(120, 34));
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
        b.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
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
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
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
            setText("\u2713 " + nombre);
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
            g2.setColor(encendido ? C_MEDIATOR : new Color(0xEEF1F5));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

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
            etiqueta.setPreferredSize(new Dimension(84, 20));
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
                texto.setText("\u25B6 Accion: " + t.patron);
                texto.setFont(new Font(FAMILIA, Font.BOLD, 12));
                texto.setForeground(TEXTO);
                setBackground(new Color(0xF1F3F8));
            } else {
                colorEtiqueta = t.color;
                etiqueta.setText(t.patron);
                etiqueta.setPreferredSize(new Dimension(84, 20));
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
                g2.fillRoundRect(in.left, (getHeight() - 20) / 2, 84, 20, 20, 20);
                g2.dispose();
            }
        }
    }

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

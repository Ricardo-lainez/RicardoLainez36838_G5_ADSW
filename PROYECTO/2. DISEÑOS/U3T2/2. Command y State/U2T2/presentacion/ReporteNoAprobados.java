package U2T2.presentacion;

import U2T2.logica.ControlEstudiante;
import U2T2.modelo.Estudiante;
import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.util.List;
import static U2T2.presentacion.CRUDEstudiantesGUI.*;

/** Ventana independiente de reportes: recibe únicamente estudiantes no aprobados. */
// Ventana de la sesión actual; no se utiliza serialización de vistas.
@SuppressWarnings("serial")
public final class ReporteNoAprobados extends JDialog {
    public ReporteNoAprobados(JFrame propietario, ControlEstudiante control) {
        super(propietario, "Reporte de estudiantes no aprobados", true);
        List<Estudiante> estudiantes = control.listarNoAprobados();
        TablaEstudiantes tabla = new TablaEstudiantes();
        tabla.mostrar(estudiantes);
        JPanel contenido = new JPanel(new BorderLayout(12, 16));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenido.setBackground(FONDO);
        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.add(tituloSeccion("Reporte de estudiantes no aprobados"));
        cabecera.add(ayuda("Promedio menor a 14.00 · Total: " + estudiantes.size()));
        contenido.add(cabecera, BorderLayout.NORTH);
        JPanel tarjeta = tarjeta();
        tarjeta.setLayout(new BorderLayout());
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(TARJETA);
        tarjeta.add(scroll, BorderLayout.CENTER);
        contenido.add(tarjeta, BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(ayuda(estudiantes.isEmpty() ? "No hay estudiantes no aprobados." : "Reporte del registro actual de estudiantes."), BorderLayout.WEST);
        JButton imprimir = boton("Imprimir reporte", PRIMARIO, Color.WHITE, () -> {});
        imprimir.setEnabled(!estudiantes.isEmpty());
        imprimir.addActionListener(evento -> {
            try {
                tabla.print(JTable.PrintMode.FIT_WIDTH,
                        new MessageFormat("Reporte de estudiantes no aprobados"), new MessageFormat("Página {0}"));
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir: " + ex.getMessage(), "Reporte", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cerrar = boton("Cerrar", GRIS_BOTON, TEXTO, this::dispose);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.setOpaque(false);
        acciones.add(imprimir);
        acciones.add(cerrar);
        pie.add(acciones, BorderLayout.EAST);
        contenido.add(pie, BorderLayout.SOUTH);
        setContentPane(contenido);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1240, 500);
        setMinimumSize(new Dimension(850, 350));
        setLocationRelativeTo(propietario);
    }
}

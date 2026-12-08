package U2T2.presentacion;

import U2T2.modelo.Estudiante;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import static U2T2.presentacion.CRUDEstudiantesGUI.*;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/** Tabla de consulta compartida por el CRUD y el reporte. Ninguna celda es editable. */
// Ventana de la sesión actual; no se utiliza serialización de vistas.
@SuppressWarnings("serial")
public final class TablaEstudiantes extends JTable {
    private final DefaultTableModel modelo;
    public TablaEstudiantes() {
        modelo = new DefaultTableModel(new String[]{"ID ESPE", "Apellidos", "Nombres", "Email", "Nota P1", "Nota P2", "Nota P3", "Promedio", "Resultado"}, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
        setModel(modelo);
        setFont(FUENTE);
        setForeground(TEXTO);
        setRowHeight(34);
        setShowVerticalLines(false);
        setGridColor(BORDE);
        setSelectionBackground(new Color(0xE8ECFF));
        setSelectionForeground(TEXTO);
        getTableHeader().setPreferredSize(new Dimension(0, 36));
        getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = new JLabel(String.valueOf(v));
                l.setFont(FUENTE_NEGRITA);
                l.setForeground(TEXTO_SUAVE);
                l.setOpaque(true);
                l.setBackground(new Color(0xF7F8FB));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                l.setHorizontalAlignment(c >= 4 && c <= 7 ? JLabel.CENTER : JLabel.LEFT);
                return l;
            }
        });
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getTableHeader().setReorderingAllowed(false);
        setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        int[] anchos = {100, 115, 115, 165, 50, 50, 50, 75, 100};
        for (int i = 0; i < anchos.length; i++) getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        setAutoCreateRowSorter(true);
    }
    public void mostrar(List<Estudiante> estudiantes) {
        modelo.setRowCount(0);
        for (Estudiante e : estudiantes) {
            modelo.addRow(new Object[]{e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(),
                    e.getNotaP1(), e.getNotaP2(), e.getNotaP3(), e.getPromedio(), e.getResultado()});
        }
    }
}

package U2T2.pruebas;
import U2T2.presentacion.*;
import U2T2.logica.ControlEstudiante;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import javax.imageio.ImageIO;

public class PruebaInterfazEstudiantes {
    static Object campo(Object o, String n) throws Exception {
        Field f = o.getClass().getDeclaredField(n); f.setAccessible(true); return f.get(o);
    }
    static void texto(Object o, String n, String v) throws Exception { ((JTextField)campo(o,n)).setText(v); }
    static JButton boton(Container c, String texto) {
        for (Component x : c.getComponents()) {
            if (x instanceof JButton && ((JButton)x).getText().equals(texto)) return (JButton)x;
            if (x instanceof Container) { JButton b = boton((Container)x,texto); if(b != null) return b; }
        }
        return null;
    }
    static void verificar(boolean b, String m) { if(!b) throw new AssertionError(m); }
    static void captura(Window w, String archivo) throws Exception {
        BufferedImage i = new BufferedImage(w.getWidth(),w.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g = i.createGraphics(); w.printAll(g); g.dispose(); ImageIO.write(i,"png",new File(archivo));
    }
    static void datos(CRUDEstudiantesGUI f, String id, String apellidos, String nombres, String correo, String nota) throws Exception {
        texto(f,"txtId",id); texto(f,"txtApellidos",apellidos); texto(f,"txtNombres",nombres); texto(f,"txtEmail",correo);
        texto(f,"txtP1",nota); texto(f,"txtP2",nota); texto(f,"txtP3",nota);
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            CRUDEstudiantesGUI f = new CRUDEstudiantesGUI();
            ReporteNoAprobados reporte = null;
            try {
                f.setSize(1600,960); f.setVisible(true);
                ControlEstudiante c = (ControlEstudiante)campo(f,"control");
                TablaEstudiantes tabla = (TablaEstudiantes)campo(f,"tabla");
                verificar(boton(f,"Registrar").getBackground().equals(new Color(0x6155ED)),"Color de Command según referencia");
                verificar(boton(f,"Eliminar").getBackground().equals(new Color(0xFBEDF0)),"Color de Eliminar según referencia");
                verificar(((JComboBox<?>)campo(f,"cmbBusqueda")).getItemCount()==4,"Selector de búsqueda conservado");
                verificar(!((JTextField)campo(f,"txtPromedio")).isEditable(),"Promedio no editable");
                verificar(!((JTextField)campo(f,"txtResultado")).isEditable(),"Resultado no editable");
                datos(f,"L00434011","Torres","Ana","ana@espe.edu.ec","13,50");
                verificar(((JTextField)campo(f,"txtPromedio")).getText().equals("13.50"),"Vista previa con coma decimal");
                boton(f,"Registrar").doClick();
                verificar(c.listarNoAprobados().size()==1 && tabla.getRowCount()==1,"Registrar desde GUI");
                datos(f,"L00434012","Pérez","Luis","luis@espe.edu.ec","18");
                boton(f,"Registrar").doClick();
                datos(f,"L00434013","Andrade","María","maria@espe.edu.ec","10");
                boton(f,"Registrar").doClick();
                tabla.getRowSorter().toggleSortOrder(1);
                tabla.setRowSelectionInterval(0,0);
                verificar(((JTextField)campo(f,"txtId")).getText().equals("L00434013"),"Selección ordenada");
                verificar(!((JTextField)campo(f,"txtId")).isEditable(),"ID bloqueado");
                texto(f,"txtP1","20"); texto(f,"txtP2","20"); texto(f,"txtP3","20");
                boton(f,"Actualizar").doClick();
                verificar(c.obtenerCopia("L00434013").estaAprobado(),"Actualizar cambia State");
                boton(f,"Command").doClick();
                verificar(campo(f,"vista").equals("Command") && ((JTextArea)campo(f,"areaHistorial")).isShowing(), "Command tiene su propia pantalla");
                verificar(!tabla.isShowing(),"La pestaña Command no repite el CRUD");
                verificar(((JTextArea)campo(f,"areaHistorial")).getText().contains("Actualizar ID L00434013"),"Historial real en la pestaña Command");
                boton(f,"Deshacer último").doClick();
                verificar(c.obtenerCopia("L00434013").getResultado().equals("No aprobado"),"Deshacer desde Command cambia State");
                boton(f,"State").doClick();
                verificar(campo(f,"vista").equals("State") && ((JTextArea)campo(f,"areaNoAprobados")).isShowing(),"State tiene su propia pantalla");
                verificar(((JTextArea)campo(f,"areaAprobados")).getText().contains("L00434012"),"State lista aprobados reales");
                verificar(((JTextArea)campo(f,"areaNoAprobados")).getText().contains("L00434013"),"State actualiza al deshacer");
                boton(f,"Evaluar estados").doClick();
                boton(f,"CRUD completo").doClick();
                ((JComboBox<?>)campo(f,"cmbBusqueda")).setSelectedIndex(2);
                texto(f,"txtBuscar","Luis"); boton(f,"Buscar").doClick();
                verificar(tabla.getRowCount()==1 && c.listarNoAprobados().size()==2,"Reporte independiente del filtro");
                tabla.setRowSelectionInterval(0,0); boton(f,"Eliminar").doClick();
                verificar(c.obtenerCopia("L00434012")==null,"Eliminar desde GUI");
                boton(f,"Deshacer").doClick(); boton(f,"Ver todos").doClick();
                verificar(tabla.getRowCount()==3,"Deshacer eliminación y ver todos");
                tabla.setRowSelectionInterval(0,0);
                f.validate(); captura(f,"captura_gui.png");
                boton(f,"Command").doClick(); f.validate(); captura(f,"captura_command.png");
                boton(f,"State").doClick(); f.validate(); captura(f,"captura_state.png");
                boton(f,"Reporte").doClick();
                TablaEstudiantes paginaReporte = (TablaEstudiantes)campo(f,"tablaReporte");
                verificar(paginaReporte.isShowing() && paginaReporte.getRowCount()==2,"Pestaña Reporte independiente y filtrada");
                f.validate(); captura(f,"captura_vista_reporte.png");
                boton(f,"Volver al CRUD").doClick();
                verificar(tabla.isShowing() && tabla.getRowCount()==3,"Volver al CRUD conserva los datos");
                reporte = new ReporteNoAprobados(f,c); reporte.setModal(false); reporte.setVisible(true); reporte.validate();
                TablaEstudiantes rt = encontrarTabla(reporte);
                verificar(rt.getRowCount()==2,"Ventana reporte solo no aprobados");
                for(int r=0;r<rt.getRowCount();r++) verificar(rt.getValueAt(r,8).equals("No aprobado"),"Fila aprobada excluida");
                captura(reporte,"captura_reporte.png");
                reporte.dispose(); reporte=null;
                ControlEstudiante vacio=new ControlEstudiante();
                reporte=new ReporteNoAprobados(f,vacio);
                verificar(encontrarTabla(reporte).getRowCount()==0,"Reporte vacío");
                verificar(!boton(reporte,"Imprimir reporte").isEnabled(),"Impresión vacía deshabilitada");
                System.out.println("GUI: registro, selección ordenada, edición, eliminación, deshacer, filtro, cálculos y reporte correctos.");
            } catch (Exception e) { throw new RuntimeException(e); }
            finally { if(reporte!=null) reporte.dispose(); f.dispose(); }
        });
    }
    static TablaEstudiantes encontrarTabla(Container c) {
        for(Component x:c.getComponents()) {
            if(x instanceof TablaEstudiantes) return (TablaEstudiantes)x;
            if(x instanceof Container) { TablaEstudiantes t=encontrarTabla((Container)x); if(t!=null)return t; }
        }
        return null;
    }
}

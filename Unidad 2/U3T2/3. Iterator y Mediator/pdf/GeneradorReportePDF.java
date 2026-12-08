package U2TI1.pdf;

import U2TI1.modelo.Estudiante;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * CAPA: Reporte (servicio de salida)
 * Responsabilidad: generar un reporte PDF con la lista de estudiantes, sus notas,
 * promedio y resultado. No requiere librerias externas: escribe el PDF directamente.
 *
 * El documento incluye titulo, fecha, resumen (total, aprobados, no aprobados),
 * una tabla con todos los estudiantes y numeracion de paginas.
 */
public final class GeneradorReportePDF {

    private static final float PAGE_W = 595f;   // A4 horizontal points
    private static final float PAGE_H = 842f;   // A4 vertical points
    private static final float ROW_H = 18f;
    private static final float MARGEN = 40f;
    private static final float LIMITE_INFERIOR = 60f;

    private static final String[] CABECERAS = {
            "ID", "Apellidos y Nombres", "Email", "P1", "P2", "P3", "Prom.", "Resultado"
    };
    private static final float[] COL_X = {40f, 90f, 250f, 360f, 384f, 408f, 432f, 470f};
    private static final int[] COL_MAX = {11, 26, 25, 5, 5, 5, 6, 14};

    private GeneradorReportePDF() {
    }

    /** Genera el PDF en la ruta indicada. */
    public static void generar(String ruta, List<Estudiante> estudiantes) throws IOException {
        generar(new File(ruta), estudiantes);
    }

    public static void generar(File destino, List<Estudiante> estudiantes) throws IOException {
        List<Estudiante> lista = estudiantes == null ? new ArrayList<>() : estudiantes;
        List<String> paginas = construirPaginas(lista);
        byte[] pdf = construirPdf(paginas);
        if (destino.getParentFile() != null) {
            destino.getParentFile().mkdirs();
        }
        Files.write(destino.toPath(), pdf);
    }

    // ------------------------------------------------------------------
    //  Construccion de las paginas (contenido de cada pagina)
    // ------------------------------------------------------------------
    private static List<String> construirPaginas(List<Estudiante> estudiantes) {
        List<String> paginas = new ArrayList<>();
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        int total = estudiantes.size();
        int aprobados = (int) estudiantes.stream().filter(Estudiante::isAprobado).count();
        int noAprobados = total - aprobados;

        int indice = 0;
        int numeroPagina = 0;
        do {
            StringBuilder p = new StringBuilder();
            boolean primera = numeroPagina == 0;
            float y;

            if (primera) {
                p.append("0.12 0.16 0.30 rg\n");
                texto(p, MARGEN, 800, 17, true, "REPORTE ACADEMICO DE ESTUDIANTES");
                p.append("0.35 0.40 0.50 rg\n");
                texto(p, MARGEN, 782, 10, false, "U2TI1 - CRUD con patrones Iterator y Mediator");
                texto(p, MARGEN, 766, 9, false, "Generado: " + fecha);
                texto(p, MARGEN, 750, 9, false,
                        "Total: " + total + "    Aprobados: " + aprobados + "    No aprobados: " + noAprobados);
                y = 706;
            } else {
                p.append("0.12 0.16 0.30 rg\n");
                texto(p, MARGEN, 806, 12, true, "Reporte academico (continuacion)");
                y = 776;
            }

            dibujarCabeceraTabla(p, y);
            y -= 20;

            int filas = 0;
            while (indice < total && y >= LIMITE_INFERIOR) {
                dibujarFila(p, y, estudiantes.get(indice));
                indice++;
                filas++;
                y -= ROW_H;
            }

            if (primera && total == 0) {
                p.append("0.35 0.40 0.50 rg\n");
                texto(p, MARGEN, y, 10, false, "No hay estudiantes registrados todavia.");
            }

            paginas.add(p.toString());
            numeroPagina++;

            // Si una pagina no pudo escribir filas (no deberia pasar) evitamos un bucle infinito.
            if (filas == 0 && indice < total) {
                break;
            }
        } while (indice < total);

        // Pie de pagina con numeracion, ahora que sabemos el total de paginas.
        int nPaginas = paginas.size();
        for (int i = 0; i < nPaginas; i++) {
            StringBuilder p = new StringBuilder(paginas.get(i));
            p.append("0.55 0.60 0.70 rg\n");
            texto(p, 250, 30, 8, false, "Pagina " + (i + 1) + " de " + nPaginas);
            paginas.set(i, p.toString());
        }
        return paginas;
    }

    private static void dibujarCabeceraTabla(StringBuilder p, float y) {
        p.append("0.90 0.92 0.96 rg\n");
        rectRelleno(p, MARGEN, y - 5, PAGE_W - 2 * MARGEN, 16);
        p.append("0.12 0.16 0.30 rg\n");
        for (int c = 0; c < CABECERAS.length; c++) {
            texto(p, COL_X[c], y, 8, true, CABECERAS[c]);
        }
        p.append("0.75 0.78 0.85 RG 0.6 w\n");
        linea(p, MARGEN, y - 6, PAGE_W - MARGEN, y - 6);
    }

    private static void dibujarFila(StringBuilder p, float y, Estudiante e) {
        p.append("0.15 0.18 0.24 rg\n");
        String[] textos = {
                recortar(e.getId(), COL_MAX[0]),
                recortar(e.getNombreCompleto(), COL_MAX[1]),
                recortar(e.getEmail(), COL_MAX[2]),
                Estudiante.formatearNota(e.getNotaP1()),
                Estudiante.formatearNota(e.getNotaP2()),
                Estudiante.formatearNota(e.getNotaP3()),
                e.getPromedioFormateado(),
                e.getResultado()
        };
        for (int c = 0; c < textos.length; c++) {
            texto(p, COL_X[c], y, 8, false, textos[c]);
        }
        p.append("0.90 0.92 0.96 RG 0.4 w\n");
        linea(p, MARGEN, y - 6, PAGE_W - MARGEN, y - 6);
    }

    // ------------------------------------------------------------------
    //  Ensamblado del PDF (objetos, xref, trailer)
    // ------------------------------------------------------------------
    private static byte[] construirPdf(List<String> contenidos) {
        int n = contenidos.size();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        escribir(out, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

        // 1: Catalogo
        escribirObjeto(out, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");

        // 2: Arbol de paginas
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(5 + 2 * i).append(" 0 R ");
        }
        escribirObjeto(out, offsets, 2,
                "<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>");

        // 3 y 4: fuentes
        escribirObjeto(out, offsets, 3,
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        escribirObjeto(out, offsets, 4,
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        // Paginas y sus contenidos
        for (int i = 0; i < n; i++) {
            int numPagina = 5 + 2 * i;
            int numContenido = numPagina + 1;
            escribirObjeto(out, offsets, numPagina,
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + (int) PAGE_W + " " + (int) PAGE_H + "] "
                            + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                            + "/Contents " + numContenido + " 0 R >>");
            escribirStream(out, offsets, numContenido, contenidos.get(i));
        }

        int totalObjetos = 4 + 2 * n;
        int xrefPos = out.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(totalObjetos + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int k = 0; k < totalObjetos; k++) {
            xref.append(String.format(Locale.US, "%010d 00000 n \n", offsets.get(k)));
        }
        xref.append("trailer\n<< /Size ").append(totalObjetos + 1).append(" /Root 1 0 R >>\n");
        xref.append("startxref\n").append(xrefPos).append("\n%%EOF\n");
        escribir(out, xref.toString());

        return out.toByteArray();
    }

    private static void escribirObjeto(ByteArrayOutputStream out, List<Integer> offsets, int num, String cuerpo) {
        offsets.add(out.size());
        escribir(out, num + " 0 obj\n" + cuerpo + "\nendobj\n");
    }

    private static void escribirStream(ByteArrayOutputStream out, List<Integer> offsets, int num, String contenido) {
        byte[] data = contenido.getBytes(StandardCharsets.ISO_8859_1);
        offsets.add(out.size());
        escribir(out, num + " 0 obj\n<< /Length " + data.length + " >>\nstream\n");
        out.write(data, 0, data.length);
        escribir(out, "\nendstream\nendobj\n");
    }

    private static void escribir(ByteArrayOutputStream out, String s) {
        byte[] data = s.getBytes(StandardCharsets.ISO_8859_1);
        out.write(data, 0, data.length);
    }

    // ------------------------------------------------------------------
    //  Utilidades de dibujo
    // ------------------------------------------------------------------
    private static void texto(StringBuilder p, float x, float y, int tam, boolean negrita, String texto) {
        p.append("BT /").append(negrita ? "F2" : "F1").append(' ').append(tam)
                .append(" Tf 1 0 0 1 ").append(fmt(x)).append(' ').append(fmt(y)).append(" Tm (")
                .append(escapar(texto)).append(") Tj ET\n");
    }

    private static void rectRelleno(StringBuilder p, float x, float y, float w, float h) {
        p.append(fmt(x)).append(' ').append(fmt(y)).append(' ')
                .append(fmt(w)).append(' ').append(fmt(h)).append(" re f\n");
    }

    private static void linea(StringBuilder p, float x1, float y1, float x2, float y2) {
        p.append(fmt(x1)).append(' ').append(fmt(y1)).append(" m ")
                .append(fmt(x2)).append(' ').append(fmt(y2)).append(" l S\n");
    }

    private static String fmt(float v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '(': sb.append("\\("); break;
                case ')': sb.append("\\)"); break;
                case '\n': case '\r': case '\t': sb.append(' '); break;
                default:
                    if (c < 32) {
                        sb.append(' ');
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    private static String recortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= max) {
            return texto;
        }
        if (max <= 2) {
            return texto.substring(0, max);
        }
        return texto.substring(0, max - 2) + "..";
    }
}

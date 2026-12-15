package bocatto.presentacion;

import java.util.*;

/** Conversión simple entre objetos Java (Map, List, String, número, booleano) y texto JSON. */
public final class Json {

    private Json() { }

    public static String escribir(Object valor) {
        StringBuilder sb = new StringBuilder();
        escribir(valor, sb);
        return sb.toString();
    }

    private static void escribir(Object v, StringBuilder sb) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof String) {
            texto((String) v, sb);
        } else if (v instanceof Number || v instanceof Boolean) {
            sb.append(v);
        } else if (v instanceof Map) {
            sb.append('{');
            boolean primero = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                if (!primero) sb.append(',');
                primero = false;
                texto(String.valueOf(e.getKey()), sb);
                sb.append(':');
                escribir(e.getValue(), sb);
            }
            sb.append('}');
        } else if (v instanceof Collection) {
            sb.append('[');
            boolean primero = true;
            for (Object o : (Collection<?>) v) {
                if (!primero) sb.append(',');
                primero = false;
                escribir(o, sb);
            }
            sb.append(']');
        } else {
            texto(v.toString(), sb);
        }
    }

    private static void texto(String s, StringBuilder sb) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        sb.append('"');
    }

    /** Lee un texto JSON y devuelve Map, List, String, Double, Boolean o null. */
    public static Object leer(String json) {
        if (json == null || json.trim().isEmpty()) return new LinkedHashMap<String, Object>();
        Lector lector = new Lector(json);
        Object valor = lector.valor();
        lector.espacios();
        if (lector.pos < json.length()) throw new IllegalArgumentException("JSON con texto sobrante");
        return valor;
    }

    private static final class Lector {
        private final String s;
        private int pos;

        Lector(String s) { this.s = s; }

        void espacios() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }

        Object valor() {
            espacios();
            if (pos >= s.length()) throw new IllegalArgumentException("JSON incompleto");
            char c = s.charAt(pos);
            if (c == '{') return objeto();
            if (c == '[') return lista();
            if (c == '"') return cadena();
            if (s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (s.startsWith("null", pos)) { pos += 4; return null; }
            return numero();
        }

        Map<String, Object> objeto() {
            Map<String, Object> mapa = new LinkedHashMap<>();
            pos++;
            espacios();
            if (s.charAt(pos) == '}') { pos++; return mapa; }
            while (true) {
                espacios();
                String clave = cadena();
                espacios();
                esperar(':');
                mapa.put(clave, valor());
                espacios();
                if (s.charAt(pos) == ',') { pos++; continue; }
                esperar('}');
                return mapa;
            }
        }

        List<Object> lista() {
            List<Object> lista = new ArrayList<>();
            pos++;
            espacios();
            if (s.charAt(pos) == ']') { pos++; return lista; }
            while (true) {
                lista.add(valor());
                espacios();
                if (s.charAt(pos) == ',') { pos++; continue; }
                esperar(']');
                return lista;
            }
        }

        String cadena() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char e = s.charAt(pos++);
                    switch (e) {
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case 'r': sb.append('\r'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'u': sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16)); pos += 4; break;
                        default: sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
        }

        Double numero() {
            int inicio = pos;
            while (pos < s.length() && "+-0123456789.eE".indexOf(s.charAt(pos)) >= 0) pos++;
            if (inicio == pos) throw new IllegalArgumentException("JSON inválido en la posición " + pos);
            return Double.valueOf(s.substring(inicio, pos));
        }

        void esperar(char c) {
            if (pos >= s.length() || s.charAt(pos) != c) {
                throw new IllegalArgumentException("Se esperaba '" + c + "' en la posición " + pos);
            }
            pos++;
        }
    }
}

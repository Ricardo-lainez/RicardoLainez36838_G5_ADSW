package bocatto.presentacion;

import bocatto.datos.AlmacenDatos;
import bocatto.datos.RepositorioPedido;
import bocatto.logica.BitacoraPatrones;
import bocatto.logica.control.*;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.ObservadorPedido;
import bocatto.logica.strategy.DatosPago;
import bocatto.modelo.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * Capa de presentación: servidor web que entrega las pantallas (HTML) y la API que usan.
 * Cada ruta llama al control del caso de uso que le toca.
 */
public class ServidorWeb {
    private final int puerto;
    private HttpServer servidor;

    private final ControlAutenticacion controlAutenticacion = new ControlAutenticacion();
    private final ControlPedido controlPedido = new ControlPedido();
    private final ControlPedidoTelefonico controlTelefonico = new ControlPedidoTelefonico();
    private final ControlPedidoQR controlQR = new ControlPedidoQR();
    private final ControlPreparacion controlPreparacion = new ControlPreparacion();
    private final ControlCobro controlCobro = new ControlCobro();
    private final ControlConsultaEstado controlConsulta = new ControlConsultaEstado();
    private final ControlConfiguracion controlConfiguracion = new ControlConfiguracion();
    private final RepositorioPedido repositorioPedido = new RepositorioPedido();

    public ServidorWeb(int puerto) {
        this.puerto = puerto;
    }

    public void iniciar() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        servidor.setExecutor(Executors.newCachedThreadPool());
        servidor.createContext("/", this::atender);
        servidor.start();
    }

    // ------------------------------------------------------------------ enrutado

    private void atender(HttpExchange ex) throws IOException {
        String ruta = ex.getRequestURI().getPath();
        try {
            if (ruta.startsWith("/api/")) {
                api(ex, ruta.substring(4), ex.getRequestMethod());
            } else {
                estatico(ex, ruta);
            }
        } catch (AccesoDenegado e) {
            responder(ex, e.codigo, error(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            responder(ex, 500, error("Error interno: " + e.getMessage()));
        } finally {
            ex.close();
        }
    }

    private void api(HttpExchange ex, String ruta, String metodo) throws Exception {
        Map<String, String> q = parametros(ex.getRequestURI().getRawQuery());
        boolean post = "POST".equals(metodo);

        // ---------- Tiempo real (Observer hacia el navegador)
        if (ruta.equals("/eventos")) {
            String canal = q.getOrDefault("canal", "");
            if (!canal.equals("cliente")) {
                Usuario u = requerirSesion(ex);
                if (!puede(u, permisoDeCanal(canal))) throw new AccesoDenegado(403, "Sin permiso para este canal.");
            }
            CanalesTiempoReal.conectar(canal, ex);
            return;
        }

        // ---------- CU 0-0: autenticación
        if (ruta.equals("/login") && post) {
            Map<String, Object> b = cuerpo(ex);
            Resultado r = controlAutenticacion.autenticar(texto(b, "usuario"), texto(b, "contrasena"));
            Map<String, Object> resp = Mapeador.resultado(r);
            if (r.isExito()) {
                Usuario u = (Usuario) r.getDato();
                String token = Sesiones.crear(u);
                ex.getResponseHeaders().add("Set-Cookie", "bocatto=" + token + "; Path=/; HttpOnly; SameSite=Lax");
                resp.put("usuario", usuario(u));
            }
            responder(ex, r.isExito() ? 200 : 400, resp);
            return;
        }
        if (ruta.equals("/logout") && post) {
            Usuario u = Sesiones.buscar(cookie(ex));
            if (u != null) BitacoraPatrones.sistema(u.getNombreUsuario() + " cerró sesión");
            Sesiones.cerrar(cookie(ex));
            ex.getResponseHeaders().add("Set-Cookie", "bocatto=; Path=/; Max-Age=0");
            responder(ex, 200, ok("Sesión cerrada"));
            return;
        }
        if (ruta.equals("/sesion")) {
            Usuario u = Sesiones.buscar(cookie(ex));
            if (u == null) throw new AccesoDenegado(401, "Inicia sesión.");
            responder(ex, 200, usuario(u));
            return;
        }
        if (ruta.equals("/info")) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("urlRed", urlRed());
            responder(ex, 200, m);
            return;
        }

        // ---------- Cliente por QR (no necesita sesión): CU 0-3 y CU 0-6
        if (ruta.equals("/qr/menu")) {
            Mesa mesa = controlQR.identificarMesa(q.get("qr"));
            if (mesa == null) {
                responder(ex, 404, error("Este código QR no corresponde a ninguna mesa."));
                return;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("mesa", mesa.getNumero());
            m.put("productos", Mapeador.productos(controlQR.obtenerMenu()));
            m.put("promociones", Mapeador.promociones(controlQR.obtenerPromocionesVigentes()));
            responder(ex, 200, m);
            return;
        }
        if (ruta.equals("/qr/pedido") && post) {
            Map<String, Object> b = cuerpo(ex);
            Resultado r = controlQR.registrarPedidoQR(texto(b, "qr"), items(b), texto(b, "observaciones"));
            responder(ex, r.isExito() ? 200 : 400, Mapeador.resultado(r));
            return;
        }
        if (ruta.equals("/estado")) {
            Resultado r = q.containsKey("qr") ? controlConsulta.consultarPorQR(q.get("qr"))
                    : controlConsulta.consultarPorNumero(q.getOrDefault("pedido", ""));
            responder(ex, r.isExito() ? 200 : 404, Mapeador.resultado(r));
            return;
        }

        // ---------- Desde aquí todo necesita sesión
        Usuario u = requerirSesion(ex);

        if (ruta.equals("/menu")) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("productos", Mapeador.productos(controlQR.obtenerMenu()));
            m.put("mesas", Mapeador.mesas(controlConfiguracion.listarMesas()));
            responder(ex, 200, m);
            return;
        }

        // Plano del salón: cada mesa con su pedido sin pagar más reciente (si tiene)
        if (ruta.equals("/salon")) {
            List<Map<String, Object>> salon = new ArrayList<>();
            for (Mesa mesa : controlConfiguracion.listarMesas()) {
                Map<String, Object> m = Mapeador.mesa(mesa);
                List<Pedido> activos = repositorioPedido.buscarPorMesa(mesa.getNumero());
                m.put("pedidosActivos", activos.size());
                m.put("pedido", activos.isEmpty() ? null : Mapeador.pedido(activos.get(0)));
                salon.add(m);
            }
            responder(ex, 200, salon);
            return;
        }

        // CU 0-1
        if (ruta.equals("/pedidos/mesa") && post) {
            permiso(u, "mesa");
            Map<String, Object> b = cuerpo(ex);
            Resultado r = controlPedido.registrarPedido(entero(b, "mesa"), items(b), texto(b, "observaciones"),
                    u.getNombreUsuario());
            responder(ex, r.isExito() ? 200 : 400, Mapeador.resultado(r));
            return;
        }
        // CU 0-2
        if (ruta.equals("/pedidos/telefono") && post) {
            permiso(u, "telefono");
            Map<String, Object> b = cuerpo(ex);
            Resultado r = controlTelefonico.registrarPedidoTelefonico(items(b), texto(b, "nombre"),
                    texto(b, "telefono"), texto(b, "tipoEntrega"), texto(b, "direccion"),
                    texto(b, "observaciones"), u.getNombreUsuario());
            responder(ex, r.isExito() ? 200 : 400, Mapeador.resultado(r));
            return;
        }
        // CU 0-4
        if (ruta.equals("/cocina/pedidos")) {
            permiso(u, "cocina");
            responder(ex, 200, Mapeador.pedidos(controlPreparacion.listarPendientes()));
            return;
        }
        if (ruta.equals("/cocina/estado") && post) {
            permiso(u, "cocina");
            Map<String, Object> b = cuerpo(ex);
            EstadoPedido nuevo;
            try {
                nuevo = EstadoPedido.valueOf(texto(b, "estado"));
            } catch (IllegalArgumentException e) {
                nuevo = null;
            }
            Resultado r = controlPreparacion.cambiarEstado(texto(b, "id"), nuevo);
            responder(ex, r.isExito() ? 200 : 400, Mapeador.resultado(r));
            return;
        }
        // CU 0-5
        if (ruta.equals("/caja/buscar")) {
            permiso(u, "caja");
            List<Pedido> encontrados = new ArrayList<>();
            if (q.containsKey("pedido") && !q.get("pedido").isEmpty()) {
                Pedido p = controlCobro.buscarPedido(q.get("pedido"));
                if (p != null) encontrados.add(p);
            } else {
                encontrados = controlCobro.buscarPedidosPorMesa(enteroTexto(q.get("mesa")));
            }
            responder(ex, 200, Mapeador.pedidos(encontrados));
            return;
        }
        if (ruta.equals("/caja/pendientes")) {
            permiso(u, "caja");
            List<Pedido> porCobrar = controlCobro.listarPorCobrar();
            responder(ex, 200, Mapeador.pedidos(porCobrar));
            return;
        }
        if (ruta.equals("/caja/pagar") && post) {
            permiso(u, "caja");
            Map<String, Object> b = cuerpo(ex);
            DatosPago datos = new DatosPago(numero(b, "recibido"), texto(b, "comprobante"));
            Resultado r = controlCobro.registrarPago(texto(b, "id"), texto(b, "metodo"), datos);
            responder(ex, r.isExito() ? 200 : 400, Mapeador.resultado(r));
            return;
        }

        // CU 0-7
        if (ruta.startsWith("/admin/")) {
            permiso(u, "admin");
            admin(ex, ruta.substring(6), post);
            return;
        }
        if (ruta.equals("/monitor")) {
            permiso(u, "monitor");
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("historial", BitacoraPatrones.getHistorial());
            List<Map<String, Object>> obs = new ArrayList<>();
            for (ObservadorPedido o : CentralNotificaciones.obtener().getObservadores()) {
                Map<String, Object> om = new LinkedHashMap<>();
                om.put("nombre", o.getNombre());
                obs.add(om);
            }
            m.put("observadores", obs);
            List<String> estrategias = new ArrayList<>();
            for (String k : controlCobro.getEstrategias().keySet()) {
                estrategias.add(controlCobro.getEstrategias().get(k).getClass().getSimpleName());
            }
            m.put("estrategias", estrategias);
            Map<String, Object> conectados = new LinkedHashMap<>();
            for (String c : Arrays.asList("cocina", "caja", "mesero", "cliente")) {
                conectados.put(c, CanalesTiempoReal.conectados(c));
            }
            m.put("pantallasAbiertas", conectados);
            responder(ex, 200, m);
            return;
        }
        throw new AccesoDenegado(404, "Ruta no encontrada: " + ruta);
    }

    private void admin(HttpExchange ex, String ruta, boolean post) throws IOException {
        Map<String, Object> b = post ? cuerpo(ex) : null;
        Resultado r = null;
        if (ruta.equals("/productos")) {
            if (post) {
                r = controlConfiguracion.guardarProducto(texto(b, "id"), texto(b, "nombre"), texto(b, "categoria"),
                        numero(b, "precio"), Boolean.TRUE.equals(b.get("disponible")));
            } else {
                responder(ex, 200, Mapeador.productos(controlConfiguracion.listarProductos()));
                return;
            }
        } else if (ruta.equals("/mesas")) {
            if (post) {
                r = controlConfiguracion.asignarQR(entero(b, "mesa"));
            } else {
                responder(ex, 200, Mapeador.mesas(controlConfiguracion.listarMesas()));
                return;
            }
        } else if (ruta.equals("/promociones")) {
            if (post) {
                r = controlConfiguracion.guardarPromocion(texto(b, "id"), texto(b, "descripcion"),
                        Boolean.TRUE.equals(b.get("vigente")));
            } else {
                responder(ex, 200, Mapeador.promociones(controlConfiguracion.listarPromociones()));
                return;
            }
        } else if (ruta.equals("/reportes")) {
            responder(ex, 200, controlConfiguracion.consultarReportes());
            return;
        } else if (ruta.equals("/reiniciar") && post) {
            AlmacenDatos.obtener().reiniciar();
            BitacoraPatrones.sistema("Datos reiniciados por el administrador");
            responder(ex, 200, ok("Datos reiniciados"));
            return;
        }
        if (r == null) throw new AccesoDenegado(404, "Ruta no encontrada");
        responder(ex, r.isExito() ? 200 : 400, Mapeador.resultado(r));
    }

    // ------------------------------------------------------------------ permisos

    private Usuario requerirSesion(HttpExchange ex) {
        Usuario u = Sesiones.buscar(cookie(ex));
        if (u == null) throw new AccesoDenegado(401, "Tu sesión terminó. Vuelve a ingresar.");
        return u;
    }

    private boolean puede(Usuario u, String permiso) {
        return controlAutenticacion.obtenerPermisos(u.getRol()).contains(permiso);
    }

    private void permiso(Usuario u, String permiso) {
        if (!puede(u, permiso)) {
            throw new AccesoDenegado(403, "Tu rol (" + u.getRol().getNombre() + ") no tiene acceso a esta función.");
        }
    }

    private String permisoDeCanal(String canal) {
        switch (canal) {
            case "cocina": return "cocina";
            case "caja": return "caja";
            case "mesero": return "mesa";
            case "monitor": return "monitor";
            default: return "-";
        }
    }

    private Map<String, Object> usuario(Usuario u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("usuario", u.getNombreUsuario());
        m.put("nombre", u.getNombreCompleto());
        m.put("rol", u.getRol().name());
        m.put("rolNombre", u.getRol().getNombre());
        m.put("permisos", controlAutenticacion.obtenerPermisos(u.getRol()));
        return m;
    }

    private static class AccesoDenegado extends RuntimeException {
        final int codigo;

        AccesoDenegado(int codigo, String mensaje) {
            super(mensaje);
            this.codigo = codigo;
        }
    }

    // ------------------------------------------------------------------ archivos estáticos

    private void estatico(HttpExchange ex, String ruta) throws IOException {
        if (ruta.equals("/") || ruta.isEmpty()) ruta = "/index.html";
        else if (ruta.equals("/app")) ruta = "/app.html";
        else if (ruta.startsWith("/m/")) ruta = "/menu.html";
        else if (ruta.equals("/estado")) ruta = "/estado.html";
        if (ruta.contains("..")) throw new AccesoDenegado(404, "No encontrado");
        InputStream entrada = ServidorWeb.class.getResourceAsStream("/web" + ruta);
        if (entrada == null) {
            responder(ex, 404, error("No encontrado"));
            return;
        }
        byte[] bytes = leerTodo(entrada);
        ex.getResponseHeaders().set("Content-Type", tipo(ruta));
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String tipo(String ruta) {
        if (ruta.endsWith(".html")) return "text/html; charset=utf-8";
        if (ruta.endsWith(".css")) return "text/css; charset=utf-8";
        if (ruta.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (ruta.endsWith(".png")) return "image/png";
        if (ruta.endsWith(".svg")) return "image/svg+xml";
        if (ruta.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }

    // ------------------------------------------------------------------ utilidades HTTP

    private void responder(HttpExchange ex, int codigo, Object datos) throws IOException {
        byte[] bytes = Json.escribir(datos).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Map<String, Object> ok(String mensaje) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", true);
        m.put("mensaje", mensaje);
        return m;
    }

    private Map<String, Object> error(String mensaje) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", false);
        m.put("mensaje", mensaje);
        return m;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> cuerpo(HttpExchange ex) throws IOException {
        String texto = new String(leerTodo(ex.getRequestBody()), StandardCharsets.UTF_8);
        Object valor = Json.leer(texto);
        if (!(valor instanceof Map)) throw new AccesoDenegado(400, "Datos inválidos");
        return (Map<String, Object>) valor;
    }

    private static byte[] leerTodo(InputStream entrada) throws IOException {
        try (InputStream in = entrada) {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) salida.write(buffer, 0, n);
            return salida.toByteArray();
        }
    }

    private String cookie(HttpExchange ex) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) return null;
        for (String linea : cookies) {
            for (String parte : linea.split(";")) {
                String[] kv = parte.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals("bocatto")) return kv[1];
            }
        }
        return null;
    }

    private static Map<String, String> parametros(String query) throws UnsupportedEncodingException {
        Map<String, String> m = new HashMap<>();
        if (query == null) return m;
        for (String par : query.split("&")) {
            String[] kv = par.split("=", 2);
            m.put(URLDecoder.decode(kv[0], "UTF-8"), kv.length > 1 ? URLDecoder.decode(kv[1], "UTF-8") : "");
        }
        return m;
    }

    private static String texto(Map<String, Object> b, String clave) {
        Object v = b.get(clave);
        if (v == null) return "";
        if (v instanceof Double && ((Double) v) == Math.floor((Double) v)) return String.valueOf(((Double) v).longValue());
        return v.toString();
    }

    private static double numero(Map<String, Object> b, String clave) {
        Object v = b.get(clave);
        if (v instanceof Number) return ((Number) v).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v).replace("$", "").replace(",", ".").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static int entero(Map<String, Object> b, String clave) {
        return (int) numero(b, clave);
    }

    private static int enteroTexto(String valor) {
        try {
            return Integer.parseInt(valor == null ? "" : valor.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<ItemSolicitado> items(Map<String, Object> b) {
        List<ItemSolicitado> lista = new ArrayList<>();
        Object v = b.get("items");
        if (v instanceof List) {
            for (Object o : (List<Object>) v) {
                if (o instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) o;
                    lista.add(new ItemSolicitado(texto(m, "id"), entero(m, "cantidad")));
                }
            }
        }
        return lista;
    }

    /** Dirección para abrir el sistema desde otro equipo o celular en la misma red WiFi. */
    public String urlRed() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                String nombre = ni.getDisplayName().toLowerCase();
                if (nombre.contains("virtual") || nombre.contains("vmware") || nombre.contains("vbox")
                        || nombre.contains("hyper-v") || nombre.contains("wsl")) continue;
                Enumeration<InetAddress> direcciones = ni.getInetAddresses();
                while (direcciones.hasMoreElements()) {
                    InetAddress d = direcciones.nextElement();
                    if (d instanceof Inet4Address && d.isSiteLocalAddress()) {
                        return "http://" + d.getHostAddress() + ":" + puerto;
                    }
                }
            }
        } catch (SocketException ignorada) {
            // sin red: se usa localhost
        }
        return "http://localhost:" + puerto;
    }
}

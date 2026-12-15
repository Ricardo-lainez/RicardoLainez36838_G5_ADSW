package bocatto.logica.control;

import bocatto.datos.RepositorioConfiguracion;
import bocatto.datos.RepositorioPedido;
import bocatto.modelo.*;

import java.util.*;

/** CU 0-7 / RF-08: el administrador maneja el menú, los QR de las mesas, las promociones y los reportes. */
public class ControlConfiguracion {
    private final RepositorioConfiguracion repositorio = new RepositorioConfiguracion();
    private final RepositorioPedido repositorioPedido = new RepositorioPedido();

    public Resultado guardarProducto(String id, String nombre, String categoria, double precio, boolean disponible) {
        List<String> faltan = new ArrayList<>();
        if (nombre == null || nombre.trim().isEmpty()) faltan.add("nombre");
        if (precio <= 0) faltan.add("precio");
        if (!faltan.isEmpty()) {
            return Resultado.faltanCampos("El nombre y un precio mayor a cero son obligatorios.", faltan);
        }
        String cat = categoria == null || categoria.trim().isEmpty() ? "Otros" : categoria.trim();
        Producto producto = id == null || id.isEmpty() ? null : repositorio.buscarProducto(id);
        if (producto == null) {
            producto = new Producto(repositorio.siguienteIdProducto(), nombre.trim(), cat, precio, disponible);
        } else {
            producto.actualizarDatos(nombre.trim(), cat, precio, disponible);
        }
        repositorio.guardarProducto(producto);
        return Resultado.exito("Producto guardado: " + producto.getNombre(), producto);
    }

    public Resultado asignarQR(int numeroMesa) {
        Mesa mesa = repositorio.buscarMesa(numeroMesa);
        boolean nueva = mesa == null;
        String codigo = String.format("BOC-M%02d-%s", numeroMesa,
                Long.toString(System.currentTimeMillis() % 46656, 36).toUpperCase());
        if (nueva) {
            mesa = new Mesa(numeroMesa, codigo);
        } else {
            mesa.asignarCodigoQR(codigo);
        }
        repositorio.guardarMesa(mesa);
        return Resultado.exito((nueva ? "Mesa " + numeroMesa + " creada" : "Nuevo QR para la mesa " + numeroMesa)
                + ": " + codigo, mesa);
    }

    public Resultado guardarPromocion(String id, String descripcion, boolean vigente) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            return Resultado.faltanCampos("Escribe la descripción de la promoción.", Collections.singletonList("descripcion"));
        }
        Promocion promocion = id == null || id.isEmpty() ? null : repositorio.buscarPromocion(id);
        if (promocion == null) {
            promocion = new Promocion(repositorio.siguienteIdPromocion(), descripcion.trim(), vigente);
        } else {
            promocion.actualizar(descripcion.trim(), vigente);
        }
        repositorio.guardarPromocion(promocion);
        return Resultado.exito("Promoción guardada", promocion);
    }

    public List<Producto> listarProductos() { return repositorio.listarProductos(); }

    public List<Mesa> listarMesas() { return repositorio.listarMesas(); }

    public List<Promocion> listarPromociones() { return repositorio.listarPromociones(); }

    /** Reporte básico de pedidos: cantidad por estado y por canal, ventas y productos más vendidos. */
    public Map<String, Object> consultarReportes() {
        Map<String, Integer> porEstado = new LinkedHashMap<>();
        for (EstadoPedido e : EstadoPedido.values()) porEstado.put(e.getEtiqueta(), 0);
        Map<String, Integer> porCanal = new LinkedHashMap<>();
        for (CanalPedido c : CanalPedido.values()) porCanal.put(c.getNombre(), 0);
        Map<String, Double> porMetodo = new LinkedHashMap<>();
        Map<String, Integer> vendidos = new HashMap<>();
        double totalVendido = 0;
        List<Pedido> pedidos = repositorioPedido.listarPedidos();
        for (Pedido p : pedidos) {
            porEstado.put(p.getEstado().getEtiqueta(), porEstado.get(p.getEstado().getEtiqueta()) + 1);
            porCanal.put(p.getCanal().getNombre(), porCanal.get(p.getCanal().getNombre()) + 1);
            for (LineaPedido l : p.getLineas()) {
                Integer actual = vendidos.get(l.getNombreProducto());
                vendidos.put(l.getNombreProducto(), (actual == null ? 0 : actual) + l.getCantidad());
            }
            if (p.getEstado() == EstadoPedido.PAGADO) {
                totalVendido += p.calcularTotal();
                Double actual = porMetodo.get(p.getMetodoPago());
                porMetodo.put(p.getMetodoPago(), (actual == null ? 0 : actual) + p.calcularTotal());
            }
        }
        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(vendidos.entrySet());
        ranking.sort((a, b) -> b.getValue() - a.getValue());
        Map<String, Integer> top = new LinkedHashMap<>();
        for (int i = 0; i < ranking.size() && i < 5; i++) top.put(ranking.get(i).getKey(), ranking.get(i).getValue());

        Map<String, Object> reporte = new LinkedHashMap<>();
        reporte.put("totalPedidos", pedidos.size());
        reporte.put("totalVendido", Math.round(totalVendido * 100.0) / 100.0);
        reporte.put("porEstado", porEstado);
        reporte.put("porCanal", porCanal);
        reporte.put("porMetodo", porMetodo);
        reporte.put("masVendidos", top);
        return reporte;
    }
}

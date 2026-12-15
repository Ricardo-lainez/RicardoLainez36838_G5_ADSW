package bocatto.presentacion;

import bocatto.modelo.*;

import java.time.format.DateTimeFormatter;
import java.util.*;

/** Convierte las entidades del modelo a mapas para enviarlas como JSON a las pantallas. */
public final class Mapeador {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Mapeador() { }

    public static Map<String, Object> pedido(Pedido p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("canal", p.getCanal().name());
        m.put("canalNombre", p.getCanal().getNombre());
        m.put("origen", p.getOrigen());
        m.put("mesa", p.getNumeroMesa());
        m.put("estado", p.getEstado().name());
        m.put("estadoEtiqueta", p.getEstado().getEtiqueta());
        EstadoPedido siguiente = p.getEstado().siguienteEnCocina();
        m.put("siguienteEstado", siguiente == null ? null : siguiente.name());
        m.put("siguienteEtiqueta", siguiente == null ? null : siguiente.getEtiqueta());
        m.put("sePuedeCobrar", p.getEstado().sePuedeCobrar());
        m.put("observaciones", p.getObservaciones());
        m.put("registradoPor", p.getRegistradoPor());
        m.put("hora", p.getFechaRegistro().format(HORA));
        m.put("horaRegistro", p.getFechaRegistro().toString());
        m.put("actualizado", p.getUltimaActualizacion().format(HORA));
        m.put("total", p.calcularTotal());
        List<Map<String, Object>> lineas = new ArrayList<>();
        for (LineaPedido l : p.getLineas()) {
            Map<String, Object> lm = new LinkedHashMap<>();
            lm.put("producto", l.getNombreProducto());
            lm.put("cantidad", l.getCantidad());
            lm.put("precio", l.getPrecioUnitario());
            lm.put("subtotal", l.getSubtotal());
            lineas.add(lm);
        }
        m.put("lineas", lineas);
        if (p.getCanal() == CanalPedido.TELEFONO) {
            m.put("cliente", p.getNombreCliente());
            m.put("telefono", p.getTelefonoCliente());
            m.put("tipoEntrega", p.getTipoEntrega());
            m.put("direccion", p.getDireccionEntrega());
        }
        m.put("metodoPago", p.getMetodoPago());
        m.put("detallePago", p.getDetallePago());
        return m;
    }

    public static List<Map<String, Object>> pedidos(List<Pedido> lista) {
        List<Map<String, Object>> r = new ArrayList<>();
        for (Pedido p : lista) r.add(pedido(p));
        return r;
    }

    public static Map<String, Object> producto(Producto p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("nombre", p.getNombre());
        m.put("categoria", p.getCategoria());
        m.put("precio", p.getPrecio());
        m.put("disponible", p.estaDisponible());
        return m;
    }

    public static List<Map<String, Object>> productos(List<Producto> lista) {
        List<Map<String, Object>> r = new ArrayList<>();
        for (Producto p : lista) r.add(producto(p));
        return r;
    }

    public static Map<String, Object> mesa(Mesa mesa) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("numero", mesa.getNumero());
        m.put("codigoQR", mesa.getCodigoQR());
        return m;
    }

    public static List<Map<String, Object>> mesas(List<Mesa> lista) {
        List<Map<String, Object>> r = new ArrayList<>();
        for (Mesa x : lista) r.add(mesa(x));
        return r;
    }

    public static List<Map<String, Object>> promociones(List<Promocion> lista) {
        List<Map<String, Object>> r = new ArrayList<>();
        for (Promocion p : lista) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("descripcion", p.getDescripcion());
            m.put("vigente", p.estaVigente());
            r.add(m);
        }
        return r;
    }

    public static Map<String, Object> resultado(Resultado r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", r.isExito());
        m.put("mensaje", r.getMensaje());
        m.put("camposFaltantes", r.getCamposFaltantes());
        Object dato = r.getDato();
        if (dato instanceof Pedido) m.put("pedido", pedido((Pedido) dato));
        else if (dato instanceof Producto) m.put("producto", producto((Producto) dato));
        else if (dato instanceof Mesa) m.put("mesa", mesa((Mesa) dato));
        return m;
    }
}

package bocatto.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Entidad central del sistema. La usan todos los casos de uso de nivel 0. */
public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final CanalPedido canal;
    private final int numeroMesa;
    private final List<LineaPedido> lineas;
    private final String observaciones;
    private final String registradoPor;
    private final LocalDateTime fechaRegistro;

    // Solo para pedidos telefónicos (CU 0-2)
    private String nombreCliente;
    private String telefonoCliente;
    private String tipoEntrega;
    private String direccionEntrega;

    private EstadoPedido estado;
    private LocalDateTime ultimaActualizacion;
    private String metodoPago;
    private String detallePago;
    private boolean mesaLiberada;

    public Pedido(String id, CanalPedido canal, int numeroMesa, List<LineaPedido> lineas,
                  String observaciones, String registradoPor) {
        this.id = id;
        this.canal = canal;
        this.numeroMesa = numeroMesa;
        this.lineas = new ArrayList<>(lineas);
        this.observaciones = observaciones == null ? "" : observaciones.trim();
        this.registradoPor = registradoPor;
        this.fechaRegistro = LocalDateTime.now();
        this.ultimaActualizacion = fechaRegistro;
        this.estado = EstadoPedido.PENDIENTE;
    }

    public void asignarDatosCliente(String nombre, String telefono, String tipoEntrega, String direccion) {
        this.nombreCliente = nombre;
        this.telefonoCliente = telefono;
        this.tipoEntrega = tipoEntrega;
        this.direccionEntrega = direccion;
    }

    public double calcularTotal() {
        double total = 0;
        for (LineaPedido linea : lineas) {
            total += linea.getSubtotal();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public void cambiarEstado(EstadoPedido nuevoEstado) {
        this.estado = nuevoEstado;
        this.ultimaActualizacion = LocalDateTime.now();
    }

    public void registrarPago(String metodoPago, String detallePago) {
        this.metodoPago = metodoPago;
        this.detallePago = detallePago;
        cambiarEstado(EstadoPedido.PAGADO);
    }

    /** El mesero libera la mesa cuando el cliente ya se fue. Hasta entonces la mesa sigue ocupada aunque esté pagado. */
    public void liberarMesa() {
        this.mesaLiberada = true;
        this.ultimaActualizacion = LocalDateTime.now();
    }

    public boolean isMesaLiberada() { return mesaLiberada; }

    /** Texto corto para saber de dónde viene el pedido: "Mesa 4", "Teléfono · entrega", etc. */
    public String getOrigen() {
        if (canal == CanalPedido.TELEFONO) {
            return "Teléfono · " + ("domicilio".equals(tipoEntrega) ? "entrega" : "retiro");
        }
        return "Mesa " + numeroMesa + (canal == CanalPedido.QR ? " · QR" : "");
    }

    public String getId() { return id; }
    public CanalPedido getCanal() { return canal; }
    public int getNumeroMesa() { return numeroMesa; }
    public List<LineaPedido> getLineas() { return Collections.unmodifiableList(lineas); }
    public String getObservaciones() { return observaciones; }
    public String getRegistradoPor() { return registradoPor; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public LocalDateTime getUltimaActualizacion() { return ultimaActualizacion; }
    public EstadoPedido getEstado() { return estado; }
    public String getNombreCliente() { return nombreCliente; }
    public String getTelefonoCliente() { return telefonoCliente; }
    public String getTipoEntrega() { return tipoEntrega; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public String getMetodoPago() { return metodoPago; }
    public String getDetallePago() { return detallePago; }
}

package bocatto.modelo;

/** Por dónde entra el pedido: CU 0-1 (mesa), CU 0-2 (teléfono) o CU 0-3 (QR). */
public enum CanalPedido {
    MESA("Mesa"),
    TELEFONO("Teléfono"),
    QR("QR");

    private final String nombre;

    CanalPedido(String nombre) { this.nombre = nombre; }

    public String getNombre() { return nombre; }
}

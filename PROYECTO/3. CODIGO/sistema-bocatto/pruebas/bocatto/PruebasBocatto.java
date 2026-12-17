package bocatto;

import bocatto.datos.RepositorioPedido;
import bocatto.logica.control.*;
import bocatto.logica.observer.CentralNotificaciones;
import bocatto.logica.observer.EventoPedido;
import bocatto.logica.observer.ObservadorPedido;
import bocatto.logica.strategy.DatosPago;
import bocatto.logica.strategy.PagoDigital;
import bocatto.logica.strategy.PagoEfectivo;
import bocatto.modelo.EstadoPedido;
import bocatto.modelo.Pedido;
import bocatto.modelo.Resultado;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pruebas de los casos de uso y de los patrones, sin librerías externas.
 * Se corren con pruebas.bat y usan una carpeta de datos temporal.
 */
public class PruebasBocatto {
    private static int pasadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8"));
        System.out.println("Pruebas del Sistema Bocatto\n");

        // CU 0-0
        ControlAutenticacion auth = new ControlAutenticacion();
        verificar("CU 0-0 rechaza campos vacíos", !auth.autenticar("", "").isExito());
        verificar("CU 0-0 rechaza contraseña incorrecta", !auth.autenticar("mesero01", "mal").isExito());
        verificar("CU 0-0 acepta credenciales correctas", auth.autenticar("mesero01", "mesero123").isExito());

        // Observer: un observador de prueba cuenta los avisos
        final List<String> avisos = new ArrayList<>();
        ObservadorPedido espia = new ObservadorPedido() {
            public void actualizar(EventoPedido e) { avisos.add(e.getTipo().name()); }
            public String getNombre() { return "ObservadorDePrueba"; }
        };
        CentralNotificaciones.obtener().suscribir(espia);

        // CU 0-1
        ControlPedido pedidos = new ControlPedido();
        verificar("CU 0-1 no registra pedido sin productos",
                !pedidos.registrarPedido(4, new ArrayList<ItemSolicitado>(), "", "prueba").isExito());
        Resultado r = pedidos.registrarPedido(4, Arrays.asList(new ItemSolicitado("P01", 2),
                new ItemSolicitado("P05", 1), new ItemSolicitado("P06", 2)), "sin cebolla", "prueba");
        Pedido p = (Pedido) r.getDato();
        verificar("CU 0-1 registra pedido en estado pendiente", r.isExito() && p.getEstado() == EstadoPedido.PENDIENTE);
        verificar("CU 0-1 calcula el total ($19.00)", p.calcularTotal() == 19.00);
        verificar("Observer: la central avisó el pedido nuevo", avisos.contains("PEDIDO_REGISTRADO"));

        // CU 0-2
        ControlPedidoTelefonico tel = new ControlPedidoTelefonico();
        Resultado rt = tel.registrarPedidoTelefonico(new ArrayList<ItemSolicitado>(), "", "", "domicilio", "", "", "prueba");
        verificar("CU 0-2 señala los campos que faltan",
                !rt.isExito() && rt.getCamposFaltantes().containsAll(Arrays.asList("nombre", "telefono", "direccion")));

        // CU 0-3
        ControlPedidoQR qr = new ControlPedidoQR();
        verificar("CU 0-3 rechaza un QR que no existe",
                !qr.registrarPedidoQR("XXX", Arrays.asList(new ItemSolicitado("P01", 1)), "").isExito());
        verificar("CU 0-3 registra pedido por QR",
                qr.registrarPedidoQR("BOC-M07", Arrays.asList(new ItemSolicitado("P06", 2)), "").isExito());

        // CU 0-4
        ControlPreparacion cocina = new ControlPreparacion();
        ControlCobro caja = new ControlCobro();
        verificar("CU 0-5 no cobra un pedido pendiente",
                !caja.registrarPago(p.getId(), "efectivo", new DatosPago(50, "")).isExito());
        verificar("CU 0-4 no deja saltar estados", !cocina.cambiarEstado(p.getId(), EstadoPedido.LISTO).isExito());
        verificar("CU 0-4 pasa a en preparación", cocina.cambiarEstado(p.getId(), EstadoPedido.EN_PREPARACION).isExito());
        verificar("CU 0-4 pasa a listo", cocina.cambiarEstado(p.getId(), EstadoPedido.LISTO).isExito());
        verificar("Observer: la central avisó el cambio de estado", avisos.contains("ESTADO_CAMBIADO"));

        // Strategy
        verificar("Strategy: PagoEfectivo rechaza $15 para $19",
                !new PagoEfectivo().pagar(19, new DatosPago(15, "")).isAprobado());
        verificar("Strategy: PagoEfectivo da $1 de cambio con $20",
                new PagoEfectivo().pagar(19, new DatosPago(20, "")).getCambio() == 1.00);
        verificar("Strategy: PagoDigital exige comprobante",
                !new PagoDigital().pagar(19, new DatosPago(0, "")).isAprobado());

        // CU 0-5
        verificar("CU 0-5 cobra con transferencia y deja el pedido pagado",
                caja.registrarPago(p.getId(), "digital", new DatosPago(0, "TRX-1234")).isExito()
                        && p.getEstado() == EstadoPedido.PAGADO);
        verificar("Observer: la central avisó el pago", avisos.contains("PEDIDO_PAGADO"));
        verificar("CU 0-1 la mesa sigue ocupada después del pago hasta liberarla",
                !new RepositorioPedido().buscarOcupandoMesa(4).isEmpty()
                        && pedidos.liberarMesa(4).isExito()
                        && new RepositorioPedido().buscarOcupandoMesa(4).isEmpty());

        // CU 0-6
        verificar("CU 0-6 consulta el estado por número",
                new ControlConsultaEstado().consultarPorNumero(p.getId()).isExito());

        // CU 0-7
        ControlConfiguracion admin = new ControlConfiguracion();
        verificar("CU 0-7 no guarda producto sin nombre", !admin.guardarProducto("", "", "", 2, true).isExito());
        verificar("CU 0-7 guarda producto nuevo", admin.guardarProducto("", "Jugo natural", "Bebidas", 2.25, true).isExito());
        verificar("CU 0-7 genera reporte", ((Integer) admin.consultarReportes().get("totalPedidos")) >= 2);

        System.out.println("\nResultado: " + pasadas + " pruebas pasaron, " + fallidas + " fallaron.");
        System.exit(fallidas == 0 ? 0 : 1);
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) pasadas++; else fallidas++;
        System.out.println((condicion ? "  [OK]    " : "  [FALLA] ") + nombre);
    }
}

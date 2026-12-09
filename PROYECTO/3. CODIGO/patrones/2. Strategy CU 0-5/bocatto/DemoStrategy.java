package bocatto;

import bocatto.control.ControlCobro;
import bocatto.modelo.Pedido;
import bocatto.strategy.PagoDigital;
import bocatto.strategy.PagoEfectivo;

/** Patron Strategy en CU 0-5 Cobrar pedido en la caja. */
public class DemoStrategy {
    public static void main(String[] args) {
        ControlCobro controlCobro = new ControlCobro();   // contexto

        Pedido p1 = new Pedido("0045", 4, 19.00);
        Pedido p2 = new Pedido("0046", 7, 12.50);
        Pedido p3 = new Pedido("0047", 2, 8.75);
        p1.setEstado("listo");   // estos pedidos ya pasaron por cocina (CU 0-4)
        p2.setEstado("listo");

        System.out.println("=== PATRON STRATEGY - CU 0-5 Cobrar pedido en la caja ===");
        System.out.println("Contexto: ControlCobro. Estrategias: PagoEfectivo y PagoDigital\n");

        System.out.println("--- El cajero elige efectivo: ControlCobro usa PagoEfectivo ---");
        controlCobro.seleccionarMetodoPago(new PagoEfectivo());
        System.out.println(p1);
        System.out.println("Recibe $15: " + controlCobro.registrarPago(p1, "15"));
        System.out.println("Recibe $20: " + controlCobro.registrarPago(p1, "20"));
        System.out.println(p1);

        System.out.println("\n--- El cajero cambia a transferencia: mismo metodo, otra estrategia ---");
        controlCobro.seleccionarMetodoPago(new PagoDigital());
        System.out.println(p2);
        System.out.println("Sin comprobante:  " + controlCobro.registrarPago(p2, ""));
        System.out.println("Con TRX-88123:    " + controlCobro.registrarPago(p2, "TRX-88123"));
        System.out.println(p2);

        System.out.println("\n--- Regla del RF-06, igual para cualquier metodo: solo se cobra un pedido listo ---");
        System.out.println(p3);
        System.out.println("Intento de cobro: " + controlCobro.registrarPago(p3, "TRX-90000"));
    }
}

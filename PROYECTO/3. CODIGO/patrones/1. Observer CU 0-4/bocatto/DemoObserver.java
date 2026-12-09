package bocatto;

import bocatto.control.ControlPedido;
import bocatto.control.ControlPreparacion;
import bocatto.modelo.Pedido;
import bocatto.observer.CentralNotificaciones;
import bocatto.observer.PantallaCaja;
import bocatto.observer.PantallaCocina;
import bocatto.observer.PantallaEstadoPedido;
import bocatto.observer.PantallaMesero;

/** Patron Observer en CU 0-4 Gestionar preparacion del pedido (se conecta con CU 0-1, CU 0-5 y CU 0-6). */
public class DemoObserver {
    public static void main(String[] args) {
        CentralNotificaciones central = new CentralNotificaciones();      // sujeto
        central.suscribir(new PantallaCocina());                          // CU 0-4
        central.suscribir(new PantallaEstadoPedido());                    // CU 0-6
        central.suscribir(new PantallaCaja());                            // CU 0-5
        ControlPedido controlPedido = new ControlPedido(central);
        ControlPreparacion controlPreparacion = new ControlPreparacion(central);

        System.out.println("=== PATRON OBSERVER - CU 0-4 Gestionar preparacion del pedido ===");
        System.out.println("Suscritos: PantallaCocina, PantallaEstadoPedido (cliente) y PantallaCaja\n");

        System.out.println("--- CU 0-1: el mesero registra dos pedidos (evento NUEVO_PEDIDO) ---");
        Pedido p1 = controlPedido.registrarPedido("0045", 4, 19.00);
        Pedido p2 = controlPedido.registrarPedido("0046", 7, 12.50);

        System.out.println("\n--- CU 0-4: el cocinero cambia el estado (evento CAMBIO_ESTADO) ---");
        System.out.println(controlPreparacion.cambiarEstado(p1, "en preparacion"));
        System.out.println(controlPreparacion.cambiarEstado(p1, "listo"));

        System.out.println("\n--- Regla del RF-05: no se puede saltar un estado, no se avisa a nadie ---");
        System.out.println(controlPreparacion.cambiarEstado(p2, "listo"));

        System.out.println("\n--- Ventaja: se suscribe PantallaMesero sin tocar ningun control ---");
        central.suscribir(new PantallaMesero());
        System.out.println(controlPreparacion.cambiarEstado(p1, "listo para entregar"));
    }
}

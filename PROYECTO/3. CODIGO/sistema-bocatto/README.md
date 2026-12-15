# Sistema de Gestión de Pedidos Bocatto Valley

Proyecto del Grupo 5 de Análisis y Diseño de Software (ESPE, NRC 36838).
Es el sistema web completo que cubre los 8 casos de uso de nivel 0 (CU 0-0 a CU 0-7) y los requisitos RF-01 a RF-08 de la ERS. Tiene aplicados los patrones **Observer** (CU 0-4) y **Strategy** (CU 0-5).

## Cómo correrlo

Solo se necesita Java 8 o superior. No usa librerías externas ni base de datos aparte.

1. Doble clic en `ejecutar.bat`.
2. Se abre el navegador en `http://localhost:8080`. Si no se abre, entra a esa dirección.
3. La consola queda abierta y ahí se imprime cada vez que actúa un patrón.

Para abrirlo desde un celular conectado al mismo WiFi, usa la dirección que sale en la consola como "Desde el celular" o escanea el QR de una mesa en Administración > Mesas y QR.

Otros archivos:
- `compilar.bat` vuelve a generar `bocatto.jar` desde el código fuente.
- `pruebas.bat` corre las 24 pruebas de los casos de uso y de los patrones.
- Para empezar desde cero, borra la carpeta `datos` o usa "Reiniciar datos de demostración" en Administración > Reportes.

## Usuarios de prueba

| Rol | Usuario | Contraseña | Qué ve |
|---|---|---|---|
| Mesero | mesero01 | mesero123 | Tomar pedido en mesa, estado de pedidos |
| Operador de llamadas | operador01 | operador123 | Pedido telefónico, estado de pedidos |
| Cocinero | cocinero01 | cocinero123 | Cocina |
| Cajero | cajero01 | cajero123 | Caja, estado de pedidos |
| Administrador | admin | admin123 | Todo, más Administración y Monitor de patrones |

El cliente no necesita usuario. Entra con el QR de su mesa (por ejemplo `http://localhost:8080/m/BOC-M07`).

## Qué hace cada caso de uso

| CU | Requisito | Pantalla | Control | Qué se puede probar |
|---|---|---|---|---|
| CU 0-0 | RF-01 Autenticación | Inicio de sesión | `ControlAutenticacion` | Campos vacíos, clave incorrecta y menú según el rol |
| CU 0-1 | RF-02 Pedido en mesa | Tomar pedido | `ControlPedido` | Elegir mesa, productos y observaciones. No deja enviar sin productos |
| CU 0-2 | RF-03 Pedido telefónico | Pedido telefónico | `ControlPedidoTelefonico` | Datos del cliente, domicilio o retiro, marca los campos que faltan |
| CU 0-3 | RF-04 Pedido por QR | Menú digital (celular) | `ControlPedidoQR` | El QR identifica la mesa, muestra promociones vigentes y envía a cocina |
| CU 0-4 | RF-05 Preparación | Cocina | `ControlPreparacion` | Avanza pendiente, en preparación, listo y listo para entregar. No deja saltar estados |
| CU 0-5 | RF-06 Cobro | Caja | `ControlCobro` | Efectivo con cambio o transferencia con comprobante. Solo cobra pedidos listos |
| CU 0-6 | RF-07 Consultar estado | Estado de mi pedido (celular) | `ControlConsultaEstado` | El cliente ve el avance en tiempo real sin recargar |
| CU 0-7 | RF-08 Configuración | Administración | `ControlConfiguracion` | Menú, QR de mesas, promociones y reportes |

## Cómo está organizado el código

Se usó una arquitectura por capas, con los mismos nombres de clases de los diagramas de la carpeta `2.5 Diagramas de clases por requisito`.

```
src/bocatto/
├── BocattoApp.java              arranca el sistema y suscribe los observadores
├── modelo/                      entidades: Pedido, Producto, Mesa, Usuario, Promocion, EstadoPedido...
├── datos/                       repositorios: RepositorioPedido, RepositorioUsuario, RepositorioConfiguracion
├── logica/
│   ├── control/                 un control por caso de uso
│   ├── observer/                ObservadorPedido, CentralNotificaciones, EventoPedido
│   └── strategy/                EstrategiaPago, PagoEfectivo, PagoDigital
└── presentacion/
    ├── ServidorWeb.java         rutas web y API
    └── observadores/            PantallaCocina, PantallaCaja, PantallaEstadoPedido, PantallaMesero
web/                             pantallas HTML, CSS y JavaScript
pruebas/                         pruebas de los casos de uso y patrones
docs/arquitectura_patrones.png   diagrama de clases de los patrones en el código
```

Los datos se guardan en `datos/bocatto.dat`, así no se pierden al cerrar el sistema.

## Dónde están los patrones

![Patrones en el código](docs/arquitectura_patrones.png)

### Observer en CU 0-4 Gestionar preparación del pedido

- **Problema:** cuando el cocinero cambia el estado, se tienen que enterar la cocina, la caja, el cliente y el mesero. Si el control llamara a cada pantalla, habría que tocarlo cada vez que se agrega una.
- **Solución:** `ControlPreparacion` solo publica un `EventoPedido` en `CentralNotificaciones`. Las pantallas que implementan `ObservadorPedido` se suscriben al arrancar (`BocattoApp`) y cada una decide qué hacer con el aviso.
- **Cómo se ve:** abre Cocina y Caja en dos pestañas. Al marcar un pedido como listo, la caja lo muestra sola en "Listos para cobrar" y el celular del cliente avanza su barra de progreso, sin recargar.
- **Ventaja comprobada:** `PantallaMesero` se agregó al final sin cambiar ningún control. Solo se creó la clase y se suscribió.

### Strategy en CU 0-5 Cobrar pedido en la caja

- **Problema:** el efectivo y la transferencia se validan distinto. Con un `if` por método, el control de cobro crece cada vez que se agrega una forma de pago.
- **Solución:** `ControlCobro` es el contexto y guarda las estrategias. El cajero escoge el método y el control llama a `pagar()` de esa estrategia. `PagoEfectivo` revisa que alcance y calcula el cambio. `PagoDigital` exige el comprobante.
- **Cómo se ve:** cobra el pedido de $19.00 con $15 y sale rechazado. Con $20 se aprueba con $1.00 de cambio. Por transferencia sin comprobante se rechaza.
- **Regla común:** "solo se cobra un pedido listo" está una sola vez en `ControlCobro`, para cualquier método.

### Monitor de patrones

Con el usuario `admin`, la opción **Monitor de patrones** muestra los observadores suscritos, las estrategias registradas y una bitácora en vivo con cada actuación de Observer y Strategy. Lo mismo se imprime en la consola del servidor.

## Recorrido para la exposición (5 minutos)

1. Correr `ejecutar.bat` y mostrar en la consola cómo se suscriben los 4 observadores.
2. Abrir 4 pestañas: `mesero01`, `cocinero01`, `cajero01` y `admin` en Monitor de patrones.
3. Mesero: mesa 4, 2 hamburguesas, 1 papas, 2 limonadas. Registrar. La cocina lo recibe al instante.
4. Abrir `http://localhost:8080/m/BOC-M07`, pedir desde el menú digital y entrar a "Ver el estado de mi pedido".
5. Cocina: avanzar los pedidos. El cliente ve el cambio y la caja recibe los listos (Observer).
6. Caja: cobrar con $15 (rechazo), con $20 ($1 de cambio) y otro por transferencia (Strategy).
7. Mostrar la bitácora del Monitor y los reportes en Administración.

# Patrón Observer en CU 0-4 Gestionar preparación del pedido

| Patrón | Caso de uso de nivel 0 | Aplicación técnica |
|---|---|---|
| Observer (comportamiento) | CU 0-4 Gestionar preparación del pedido (RF-05). Se conecta con CU 0-1, CU 0-2 y CU 0-3, que publican el pedido nuevo, con CU 0-5 (caja) y con CU 0-6 (cliente) | `CentralNotificaciones` es el sujeto. `ControlPedido` y `ControlPreparacion` solo publican un `EventoPedido` (`NUEVO_PEDIDO` o `CAMBIO_ESTADO`). Las pantallas que implementan `ObservadorPedido` reciben el aviso: `PantallaCocina`, `PantallaEstadoPedido`, `PantallaCaja` y `PantallaMesero` |

## Por qué se usa

El SRS pide que cada cambio de estado se refleje para el personal y el cliente, y RF-07 pide verlo en tiempo real. En la Guía 2 cada control tenía una dependencia "notifica" directa hacia `PantallaCocina`, así que para avisar también al cliente y a la caja había que cambiar los controles. Con Observer el control publica una sola vez y la central avisa a todos los suscritos.

**Ventaja:** los controles no conocen a las pantallas. En la demo se suscribe `PantallaMesero` en plena ejecución y ningún control cambia.

**Desventaja:** todos los observadores reciben todos los avisos y cada uno filtra lo suyo.

## Clases

| Rol en el patrón | Clase |
|---|---|
| Sujeto | `observer/CentralNotificaciones` |
| Observador (interfaz) | `observer/ObservadorPedido` |
| Observadores concretos | `PantallaCocina` (CU 0-4), `PantallaEstadoPedido` (CU 0-6), `PantallaCaja` (CU 0-5), `PantallaMesero` |
| Evento | `observer/EventoPedido` y `TipoEventoPedido` |
| Publican | `control/ControlPedido` (CU 0-1) y `control/ControlPreparacion` (CU 0-4) |

Diagrama: `CU04_Observer_EstadoPedido.puml` y `.png`. Tarea en Jira: [SCRUM-67](https://36838-g5.atlassian.net/browse/SCRUM-67), subtarea PAT-2 [SCRUM-68](https://36838-g5.atlassian.net/browse/SCRUM-68).

## Cómo ejecutarlo

Doble clic en `ejecutar_observer.bat`, o en PowerShell desde esta carpeta:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem bocatto -Recurse -Filter *.java).FullName
java -cp out bocatto.DemoObserver
```

## Ejecución por consola

Captura real al ejecutar `ejecutar_observer.bat`:

![Consola DemoObserver](consola_observer.jpg)

# Patrón Strategy en CU 0-5 Cobrar pedido en la caja

| Patrón | Caso de uso de nivel 0 | Aplicación técnica |
|---|---|---|
| Strategy (comportamiento) | CU 0-5 Cobrar pedido en la caja (RF-06) | `ControlCobro` es el contexto y guarda una `EstrategiaPago`. Según el botón que presiona el cajero usa `PagoEfectivo` (valida que el valor alcance y calcula el cambio) o `PagoDigital` (pide el número de comprobante). `registrarPago()` es el mismo para los dos métodos |

## Por qué se usa

El SRS dice que el cliente escoge el método de pago, efectivo o digital/transferencia, y cada uno se valida distinto. Con un `if` por método, `ControlCobro` crecería con cada forma de pago nueva. Con Strategy cada método vive en su clase y la regla del RF-06 (solo se cobra un pedido listo) se escribe una sola vez en el contexto.

**Ventaja:** se cambia de método en tiempo de ejecución y agregar tarjeta sería crear `PagoTarjeta` sin tocar `ControlCobro`.

**Desventaja:** hay más clases para algo que hoy son dos métodos de pago.

## Clases

| Rol en el patrón | Clase |
|---|---|
| Contexto | `control/ControlCobro` |
| Estrategia (interfaz) | `strategy/EstrategiaPago` |
| Estrategias concretas | `strategy/PagoEfectivo` y `strategy/PagoDigital` |

Diagrama: `CU05_Strategy_MetodoPago.puml` y `.png`. Tarea en Jira: [SCRUM-67](https://36838-g5.atlassian.net/browse/SCRUM-67), subtarea PAT-3 [SCRUM-71](https://36838-g5.atlassian.net/browse/SCRUM-71).

## Cómo ejecutarlo

Doble clic en `ejecutar_strategy.bat`, o en PowerShell desde esta carpeta:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem bocatto -Recurse -Filter *.java).FullName
java -cp out bocatto.DemoStrategy
```

## Ejecución por consola

Captura real al ejecutar `ejecutar_strategy.bat`:

![Consola DemoStrategy](consola_strategy.jpg)

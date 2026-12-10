# 2.5 Diagramas de clases por requisito

Diagrama de clases de análisis de cada requisito funcional del SRS, en el mismo orden de los sprints (por prioridad y por el flujo del sistema: primero el inicio de sesión). Cada diagrama tiene su código fuente (.puml), con el prompt como metadatos, y su imagen (.png) para verla directo en el navegador.

| Sprint | Requisito del SRS | Caso de uso | Archivo |
|---|---|---|---|
| Sprint 1 | RF-01 Autenticación de usuarios en el sistema | CU 0-0 | [REQ001_Autenticar.png](REQ001_Autenticar.png) / [.puml](REQ001_Autenticar.puml) |
| Sprint 2 | RF-02 Registro de pedidos presenciales por mesa | CU 0-1 | [REQ002_TomarPedidoMesa.png](REQ002_TomarPedidoMesa.png) / [.puml](REQ002_TomarPedidoMesa.puml) |
| Sprint 3 | RF-03 Registro de pedidos telefónicos | CU 0-2 | [REQ003_TomarPedidoTelefonico.png](REQ003_TomarPedidoTelefonico.png) / [.puml](REQ003_TomarPedidoTelefonico.puml) |
| Sprint 4 | RF-04 Registro de pedidos por QR | CU 0-3 | [REQ004_PedidoQR.png](REQ004_PedidoQR.png) / [.puml](REQ004_PedidoQR.puml) |
| Sprint 5 | RF-05 Gestionar preparación de pedido | CU 0-4 | [REQ005_PreparacionPedido.png](REQ005_PreparacionPedido.png) / [.puml](REQ005_PreparacionPedido.puml) |
| Sprint 6 | RF-06 Cobro de pedidos | CU 0-5 | [REQ006_CobroCaja.png](REQ006_CobroCaja.png) / [.puml](REQ006_CobroCaja.puml) |
| Sprint 8 | RF-07 Consultar estado del pedido | CU 0-6 | [REQ007_ConsultarEstado.png](REQ007_ConsultarEstado.png) / [.puml](REQ007_ConsultarEstado.puml) |
| Sprint 9 | RF-08 Administrar configuración del sistema | CU 0-7 | [REQ008_AdministrarConfiguracion.png](REQ008_AdministrarConfiguracion.png) / [.puml](REQ008_AdministrarConfiguracion.puml) |

El Sprint 7 (2 al 8 de diciembre) fue para aplicar los patrones Observer (CU 0-4) y Strategy (CU 0-5). Sus diagramas están en `2.6 Patrones de diseño en casos de uso`.

## REQ001 - RF-01 Autenticación de usuarios en el sistema (Sprint 1, CU 0-0)

![REQ001](REQ001_Autenticar.png)

## REQ002 - RF-02 Registro de pedidos presenciales por mesa (Sprint 2, CU 0-1)

![REQ002](REQ002_TomarPedidoMesa.png)

## REQ003 - RF-03 Registro de pedidos telefónicos (Sprint 3, CU 0-2)

![REQ003](REQ003_TomarPedidoTelefonico.png)

## REQ004 - RF-04 Registro de pedidos por QR (Sprint 4, CU 0-3)

![REQ004](REQ004_PedidoQR.png)

## REQ005 - RF-05 Gestionar preparación de pedido (Sprint 5, CU 0-4)

![REQ005](REQ005_PreparacionPedido.png)

## REQ006 - RF-06 Cobro de pedidos (Sprint 6, CU 0-5)

![REQ006](REQ006_CobroCaja.png)

## REQ007 - RF-07 Consultar estado del pedido (Sprint 8, CU 0-6)

![REQ007](REQ007_ConsultarEstado.png)

## REQ008 - RF-08 Administrar configuración del sistema (Sprint 9, CU 0-7)

![REQ008](REQ008_AdministrarConfiguracion.png)

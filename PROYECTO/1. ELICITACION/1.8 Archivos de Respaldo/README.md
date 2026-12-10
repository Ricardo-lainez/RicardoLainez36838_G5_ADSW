# 1.8 Archivos de Respaldo

Fichas de trazabilidad y modelado de los 8 requisitos, en el orden de los sprints (Sprint 1 RF-01 hasta Sprint 9 RF-08). Para cada requisito se usó un modelo de lenguaje con un prompt de ingeniería que genera el código PlantUML de su diagrama de clases. El prompt original va dentro del código como comentario de metadatos (`/' ... '/`), para que el modelo quede ligado a su requisito.

## Especificación de los requisitos usados

| Requisito funcional | Objetivo principal | Clases actoras |
|---|---|---|
| REQ001 (RF-01) | Permitir que el personal ingrese con usuario y contraseña y vea solo las funciones de su rol. | Personal del restaurante (actor), PantallaLogin, ControlAutenticacion, Usuario, RepositorioUsuario |
| REQ002 (RF-02) | Registrar el pedido de una mesa numerada con productos, cantidades y observaciones, y enviarlo a cocina en estado pendiente. | Mesero (actor), PantallaPedido, ControlPedido, Pedido, Mesa, Producto, RepositorioPedido |
| REQ003 (RF-03) | Registrar el pedido que llega por llamada con productos, datos del cliente y entrega o retiro, validar los datos obligatorios y enviarlo a cocina en estado pendiente. | Operador de llamadas (actor), PantallaPedidoTelefonico, ControlPedidoTelefonico, Pedido, Producto, RepositorioPedido |
| REQ004 (RF-04) | Permitir que el cliente haga su pedido desde el celular escaneando el QR de su mesa y eligiendo productos del menú digital. | Cliente (actor), PantallaMenuDigital, ControlPedidoQR, Pedido, Mesa, Producto, Promocion, RepositorioPedido |
| REQ005 (RF-05) | Mostrar al cocinero los pedidos pendientes y permitirle cambiar su estado siguiendo la secuencia definida. | Cocinero (actor), PantallaCocina, ControlPreparacion, Pedido, RepositorioPedido |
| REQ006 (RF-06) | Buscar el pedido de una mesa, mostrar el total y registrar el método de pago para dejarlo pagado. | Cajero (actor), PantallaCaja, ControlCobro, Pedido, Mesa, RepositorioPedido |

## Ficha de trazabilidad y modelado: REQ001 Autenticar en el sistema

**Requisito atómico:** "El sistema de gestión de pedidos Bocatto deberá permitir al personal del restaurante (Mesero, Operador, Cocinero, Cajero o Administrador) ingresar con su usuario y contraseña, validar que el usuario exista y que la contraseña sea correcta, y mostrar solo las funciones permitidas para su rol; si los datos están vacíos o son incorrectos, no deberá permitir el ingreso."

**Artefacto generado:** diagrama de clases de análisis con frontera, controlador, entidad y repositorio (PantallaLogin, ControlAutenticacion, Usuario, RepositorioUsuario).

**Metadatos embebidos:** prompt original integrado en la cabecera del archivo fuente mediante etiquetas `/' ... '/` para asegurar la trazabilidad modelo-requisito.

**Trazabilidad:** RF-01 (ERS) → CU 0-0 (Guía 1 y Guía 2) → historia REQ001 (MTZHU_G5_V1.1.xlsx) → SCRUM-14 en Jira (Sprint 1) → página en Confluence.

**Archivo de respaldo:** [REQ001_Autenticar.txt](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/1.%20ELICITACION/1.8%20Archivos%20de%20Respaldo/REQ001_Autenticar.txt)

**Diagrama:** [REQ001_Autenticar.png](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/2.%20DISE%C3%91OS/2.5%20Diagramas%20de%20clases%20por%20requisito/REQ001_Autenticar.png)

## Ficha de trazabilidad y modelado: REQ002 Tomar pedido en mesa

**Requisito atómico:** "El sistema de gestión de pedidos Bocatto deberá permitir al Mesero registrar el pedido de una mesa numerada con sus productos, cantidades y observaciones, validar que tenga al menos un producto, generar su identificador y dejarlo en estado pendiente para que lo vea cocina."

**Artefacto generado:** diagrama de clases de análisis con frontera, controlador, entidades y repositorio (PantallaPedido, ControlPedido, Pedido, Mesa, Producto, RepositorioPedido).

**Metadatos embebidos:** prompt original integrado en la cabecera del archivo fuente mediante etiquetas `/' ... '/` para asegurar la trazabilidad modelo-requisito.

**Trazabilidad:** RF-02 (ERS) → CU 0-1 (Guía 1 y Guía 2) → historia REQ002 (MTZHU_G5_V1.1.xlsx) → SCRUM-19 en Jira (Sprint 2) → página en Confluence.

**Archivo de respaldo:** [REQ002_TomarPedidoMesa.txt](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/1.%20ELICITACION/1.8%20Archivos%20de%20Respaldo/REQ002_TomarPedidoMesa.txt)

**Diagrama:** [REQ002_TomarPedidoMesa.png](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/2.%20DISE%C3%91OS/2.5%20Diagramas%20de%20clases%20por%20requisito/REQ002_TomarPedidoMesa.png)

## Ficha de trazabilidad y modelado: REQ003 Tomar pedido telefónico

**Requisito atómico:** "El sistema de gestión de pedidos Bocatto deberá permitir al Operador de llamadas registrar un pedido recibido por teléfono con sus productos, cantidades, observaciones y los datos del cliente, indicar si es para entrega a domicilio o retiro en el local, validar que estén los datos obligatorios y al menos un producto, y enviarlo a cocina en estado pendiente; si falta algún dato obligatorio, no deberá registrar el pedido y deberá señalar los campos que faltan."

**Artefacto generado:** diagrama de clases de análisis con frontera, controlador, entidades y repositorio (PantallaPedidoTelefonico, ControlPedidoTelefonico, Pedido, Producto, RepositorioPedido y PantallaCocina, que recibe el aviso del pedido nuevo).

**Metadatos embebidos:** prompt original integrado en la cabecera del archivo fuente mediante etiquetas `/' ... '/` para asegurar la trazabilidad modelo-requisito.

**Trazabilidad:** RF-03 (ERS) → CU 0-2 (Guía 1 y Guía 2) → historia REQ003 (MTZHU_G5_V1.1.xlsx) → SCRUM-27 en Jira (Sprint 3) → página en Confluence.

**Archivo de respaldo:** [REQ003_TomarPedidoTelefonico.txt](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/1.%20ELICITACION/1.8%20Archivos%20de%20Respaldo/REQ003_TomarPedidoTelefonico.txt)

**Diagrama:** [REQ003_TomarPedidoTelefonico.png](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/2.%20DISE%C3%91OS/2.5%20Diagramas%20de%20clases%20por%20requisito/REQ003_TomarPedidoTelefonico.png)

## Ficha de trazabilidad y modelado: REQ004 Realizar pedido por QR

**Requisito atómico:** "El sistema de gestión de pedidos Bocatto deberá permitir al Cliente escanear el código QR de su mesa, ver el menú digital con precios y promociones vigentes, elegir productos y cantidades y confirmar el pedido, que queda en estado pendiente y se envía a cocina."

**Artefacto generado:** diagrama de clases de análisis con frontera, controlador, entidades y repositorio (PantallaMenuDigital, ControlPedidoQR, Pedido, Mesa, Producto, Promocion, RepositorioPedido).

**Metadatos embebidos:** prompt original integrado en la cabecera del archivo fuente mediante etiquetas `/' ... '/` para asegurar la trazabilidad modelo-requisito.

**Trazabilidad:** RF-04 (ERS) → CU 0-3 (Guía 1 y Guía 2) → historia REQ004 (MTZHU_G5_V1.1.xlsx) → SCRUM-31 en Jira (Sprint 4) → página en Confluence.

**Archivo de respaldo:** [REQ004_PedidoQR.txt](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/1.%20ELICITACION/1.8%20Archivos%20de%20Respaldo/REQ004_PedidoQR.txt)

**Diagrama:** [REQ004_PedidoQR.png](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/2.%20DISE%C3%91OS/2.5%20Diagramas%20de%20clases%20por%20requisito/REQ004_PedidoQR.png)

## Ficha de trazabilidad y modelado: REQ005 Gestionar preparación del pedido

**Requisito atómico:** "El sistema de gestión de pedidos Bocatto deberá permitir al Cocinero ver los pedidos pendientes y cambiar su estado solo en la secuencia pendiente, en preparación, listo y listo para entregar, reflejando el nuevo estado para el personal y el cliente."

**Artefacto generado:** diagrama de clases de análisis con frontera, controlador, entidades y repositorio (PantallaCocina, ControlPreparacion, Pedido, RepositorioPedido).

**Metadatos embebidos:** prompt original integrado en la cabecera del archivo fuente mediante etiquetas `/' ... '/` para asegurar la trazabilidad modelo-requisito.

**Trazabilidad:** RF-05 (ERS) → CU 0-4 (Guía 1 y Guía 2) → historia REQ005 (MTZHU_G5_V1.1.xlsx) → SCRUM-44 en Jira (Sprint 5) → página en Confluence.

**Archivo de respaldo:** [REQ005_PreparacionPedido.txt](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/1.%20ELICITACION/1.8%20Archivos%20de%20Respaldo/REQ005_PreparacionPedido.txt)

**Diagrama:** [REQ005_PreparacionPedido.png](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/2.%20DISE%C3%91OS/2.5%20Diagramas%20de%20clases%20por%20requisito/REQ005_PreparacionPedido.png)

## Ficha de trazabilidad y modelado: REQ006 Cobrar pedido en la caja

**Requisito atómico:** "El sistema de gestión de pedidos Bocatto deberá permitir al Cajero buscar el pedido de una mesa por su número, verificar el detalle y el total, y registrar el método de pago (efectivo o digital/transferencia) solo si el pedido está listo, dejándolo en estado pagado."

**Artefacto generado:** diagrama de clases de análisis con frontera, controlador, entidades y repositorio (PantallaCaja, ControlCobro, Pedido, Mesa, RepositorioPedido).

**Metadatos embebidos:** prompt original integrado en la cabecera del archivo fuente mediante etiquetas `/' ... '/` para asegurar la trazabilidad modelo-requisito.

**Trazabilidad:** RF-06 (ERS) → CU 0-5 (Guía 1 y Guía 2) → historia REQ006 (MTZHU_G5_V1.1.xlsx) → SCRUM-50 en Jira (Sprint 6) → página en Confluence.

**Archivo de respaldo:** [REQ006_CobroCaja.txt](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/1.%20ELICITACION/1.8%20Archivos%20de%20Respaldo/REQ006_CobroCaja.txt)

**Diagrama:** [REQ006_CobroCaja.png](https://github.com/Ricardo-lainez/RicardoLainez36838_G5_ADSW/blob/main/PROYECTO/2.%20DISE%C3%91OS/2.5%20Diagramas%20de%20clases%20por%20requisito/REQ006_CobroCaja.png)

## REQ007 y REQ008

Fichas nuevas con el mismo prompt: `REQ007_ConsultarEstado.txt` (RF-07, CU 0-6, SCRUM-62 en el Sprint 8) y `REQ008_AdministrarConfiguracion.txt` (RF-08, CU 0-7, SCRUM-56 en el Sprint 9). Sus imágenes están en `2. DISEÑOS/2.5 Diagramas de clases por requisito`.

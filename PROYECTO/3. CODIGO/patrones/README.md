# Patrones de diseño aplicados a los casos de uso de Bocatto

Una carpeta por patrón. Cada una compila sola y tiene su demo por consola, su diagrama y su README con la justificación.

| Patrón | Caso de uso de nivel 0 | Aplicación técnica | Carpeta |
|---|---|---|---|
| Observer | CU 0-4 Gestionar preparación del pedido (avisa a CU 0-5 y CU 0-6) | `CentralNotificaciones` avisa a las pantallas de cocina, cliente, caja y mesero cuando se registra un pedido o cambia su estado | `1. Observer CU 0-4` |
| Strategy | CU 0-5 Cobrar pedido en la caja | `ControlCobro` cobra con `PagoEfectivo` o `PagoDigital` según el método que elige el cajero | `2. Strategy CU 0-5` |

La carpeta `3. Recorrido completo` tiene la demo que junta los dos patrones en un mismo pedido, desde que se registra hasta que se cobra.

Diseño y justificación: `PROYECTO/2. DISEÑOS/2.6 Patrones de diseño en casos de uso`. Jira: [SCRUM-67](https://36838-g5.atlassian.net/browse/SCRUM-67). Confluence: [Patrones de diseño en los casos de uso de nivel 0](https://36838-g5.atlassian.net/wiki/spaces/3/pages/7045121).

La misma tabla está en `Patrones_Bocatto_G5.pdf`, que es la fuente que se carga en el cuaderno de NotebookLM.

![Carpetas por patrón](carpetas_patrones.jpg)

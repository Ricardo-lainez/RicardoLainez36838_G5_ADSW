# U2TI1 - CRUD de Estudiantes con patrones Iterator y Mediator

## Proposito

Proyecto academico basado en el CRUD de estudiantes de U2T2, reorganizado para
aplicar **solo dos patrones de comportamiento**:

- **Iterator**, para recorrer la coleccion de estudiantes sin exponer su
  estructura interna.
- **Mediator**, para que el control del CRUD se comunique con la auditoria, la
  notificacion y la vista a traves de un mediador, sin que esas clases se
  conozcan entre si.


El CRUD incluye validaciones de negocio, calculo automatico de promedio y
resultado, interfaz grafica, menu por consola, pruebas y **generacion de un
reporte en PDF** con la lista de estudiantes.

## Requisitos del CRUD

| Campo | Tipo | Regla |
| --- | --- | --- |
| `id` | Texto | Obligatorio y unico, formato ESPE: `L` mayuscula + 8 digitos (ej. `L00434011`). |
| `apellidos` | Texto | Obligatorio. |
| `nombres` | Texto | Obligatorio. |
| `email` | Texto | Obligatorio, formato valido `usuario@dominio` (ej. `@espe.edu.ec`, `@gmail.com`). |
| `notaP1`, `notaP2`, `notaP3` | Decimal | Obligatorias, entre 0 y 20. |
| `promedio` | Decimal | Calculado: `(notaP1 + notaP2 + notaP3) / 3`, con 2 decimales. El usuario no lo edita. |
| `resultado` | Texto | `"Aprobado"` si el promedio es `>= 14`; en caso contrario `"No aprobado"`. |

El `promedio` y el `resultado` son **calculados** dentro de `Estudiante`: no
tienen setter ni se pueden escribir desde la interfaz (los campos se muestran de
solo lectura y se actualizan en vivo al cambiar las notas).

## Estructura de carpetas

```text
U2TI1/
├── modelo/                 Estudiante (con promedio y resultado calculados)
├── datos/                  RepositorioEstudiante (coleccion en memoria)
├── logica/
│   ├── ControlEstudiante.java   valida, coordina el CRUD, es agregado y colega
│   ├── iterator/           AgregadoEstudiante, IteradorEstudiante,
│   │                       IteradorConcreto, IteradorAprobados, IteradorReprobados
│   └── mediator/           Mediador, MediadorEstudiante, Colega,
│                           ColegaAuditoria, ColegaNotificacion, ColegaVista
├── pdf/                    GeneradorReportePDF (escribe el PDF sin librerias)
└── presentacion/           CRUDEstudiantesGUI, MenuConsolaEstudiantes,
                            PruebaCrudEstudiantes, PruebaPatrones
```

## Responsabilidades por capa

| Capa | Paquete | Responsabilidad | Clases |
| --- | --- | --- | --- |
| Presentacion | `U2TI1.presentacion` | Capturar datos, invocar la logica y mostrar resultados. No toca la persistencia. | `CRUDEstudiantesGUI`, `MenuConsolaEstudiantes`, `PruebaCrudEstudiantes`, `PruebaPatrones` |
| Logica de negocio | `U2TI1.logica` | Validar y coordinar el CRUD. | `ControlEstudiante` |
| Patron Iterator | `U2TI1.logica.iterator` | Entregar iteradores para recorrer la coleccion. | `AgregadoEstudiante`, `IteradorEstudiante`, `IteradorConcreto`, `IteradorAprobados`, `IteradorReprobados` |
| Patron Mediator | `U2TI1.logica.mediator` | Centralizar la comunicacion entre colegas. | `Mediador`, `MediadorEstudiante`, `Colega`, `ColegaAuditoria`, `ColegaNotificacion`, `ColegaVista` |
| Reporte | `U2TI1.pdf` | Generar el reporte PDF de estudiantes. | `GeneradorReportePDF` |
| Datos | `U2TI1.datos` | Guardar y devolver estudiantes en memoria. | `RepositorioEstudiante` |
| Modelo | `U2TI1.modelo` | Representar al estudiante y calcular promedio/resultado. | `Estudiante` |

## Patron Iterator

Problema que resuelve: recorrer los estudiantes (todos, solo aprobados o solo
reprobados) sin que el cliente conozca la lista interna ni sus indices.

| Rol del patron | Clase |
| --- | --- |
| Agregado (contrato) | `AgregadoEstudiante` (`crearIterador`, `crearIteradorAprobados`, `crearIteradorReprobados`) |
| Agregado concreto | `ControlEstudiante` |
| Iterador (contrato) | `IteradorEstudiante` (`haySiguiente`, `siguiente`, `reiniciar`) |
| Iteradores concretos | `IteradorConcreto` (todos), `IteradorAprobados` (salta los no aprobados) e `IteradorReprobados` (salta los aprobados) |
| Cliente | `CRUDEstudiantesGUI`, `MenuConsolaEstudiantes`, `PruebaPatrones` |

Justificacion: agregar un nuevo recorrido (por ejemplo, "solo desaprobados") es
una clase nueva que cumple `IteradorEstudiante`, sin modificar al cliente. La
tabla de la interfaz y los listados de consola se llenan recorriendo con el
iterador, no con la lista directa.

## Patron Mediator

Problema que resuelve: cuando el CRUD cambia, varios componentes (auditoria,
notificacion y vista) deben enterarse. Si se comunicaran directamente entre si,
todo quedaria acoplado. El mediador centraliza esa comunicacion.

| Rol del patron | Clase |
| --- | --- |
| Mediador (contrato) | `Mediador` (`registrar`, `notificar`) |
| Mediador concreto | `MediadorEstudiante` |
| Colega (base) | `Colega` (`enviar`, `recibir`) |
| Colegas concretos | `ControlEstudiante` (origina los cambios), `ColegaAuditoria` (bitacora), `ColegaNotificacion` (consola), `ColegaVista` (refresca la tabla) |

Flujo: el usuario registra/actualiza/elimina -> `ControlEstudiante` valida y
guarda -> llama a `enviar(...)` -> `MediadorEstudiante` reparte el mensaje a los
demas colegas -> la auditoria anota, la notificacion imprime y la vista refresca.
El control **no conoce** a ninguno de los colegas.

## Trazabilidad de requisitos

| Codigo | Requisito | Componente principal | Patron |
| --- | --- | --- | --- |
| RF-01 | Registrar estudiante con ID unico | `ControlEstudiante.agregarEstudiante` + `RepositorioEstudiante.existeId` | Mediator (avisa) |
| RF-02 | Actualizar datos sin cambiar el ID | `ControlEstudiante.actualizarEstudiante` + `RepositorioEstudiante.actualizar` | Mediator |
| RF-03 | Eliminar estudiante | `ControlEstudiante.eliminarEstudiante` | Mediator |
| RF-04 | Listar estudiantes | `crearIterador` + `IteradorConcreto` | Iterator |
| RF-05 | Listar solo aprobados | `crearIteradorAprobados` + `IteradorAprobados` | Iterator |
| RF-05b | Listar solo reprobados | `crearIteradorReprobados` + `IteradorReprobados` | Iterator |
| RF-06 | Validar campos (obligatorios, email, notas 0-20) | `ControlEstudiante.validarTodo` y derivados | - |
| RF-07 | Calcular promedio (2 decimales) y resultado | `Estudiante` (constructor) | - |
| RF-08 | Generar reporte PDF | `GeneradorReportePDF` | - |
| RF-09 | Notificar cambios a auditoria/notificacion/vista | `MediadorEstudiante` + colegas | Mediator |

## Interfaz grafica

`CRUDEstudiantesGUI` (Swing) muestra:

- **Formulario** con ID, Apellidos, Nombres, Email, Nota P1/P2/P3 y los campos
  calculados Promedio y Resultado (solo lectura, actualizados en vivo).
- Botones **Registrar, Actualizar, Eliminar, Limpiar** y **Generar reporte PDF**.
- Filtro **Todos / Aprobados / Reprobados** con la tabla llenada mediante el iterador.
- Pestana **Iterator**: botones para recorrer todos, aprobados y reprobados, y
  reiniciar el recorrido, mostrando el orden del recorrido.
- Pestana **Mediator**: ultimo mensaje y cuantas notificaciones recibio cada
  colega (Auditoria, Notificacion, Vista) mas la bitacora.

## Reporte PDF

`GeneradorReportePDF` escribe un PDF valido **sin librerias externas**. El
documento incluye:

- Titulo, fecha/hora, y resumen (total, aprobados, no aprobados).
- Tabla con ID, Apellidos y Nombres, Email, P1, P2, P3, Promedio y Resultado.
- Paginacion automatica y numeracion "Pagina X de N".

Se puede generar desde la GUI (boton **Generar reporte PDF**) o desde consola
(opcion 7). Ejemplo ya generado con las pruebas: `reporte_ejemplo.pdf`.

## Diagramas

- `diagrama_iterator.puml` / `.png`
- `diagrama_mediator.puml` / `.png`
- `diagrama_patrones_U2TI1.puml` / `.png` (diagrama general por capas)

## Como compilar y ejecutar

Ubicarse en la carpeta padre de `U2TI1` (la carpeta `Taller`) y compilar:

```powershell
javac -d . (Get-ChildItem "U2TI1" -Recurse -Filter *.java | Select-Object -ExpandProperty FullName)
```

Ejecutar la interfaz grafica:

```powershell
java -cp . U2TI1.presentacion.CRUDEstudiantesGUI
```

Ejecutar el menu por consola:

```powershell
java -cp . U2TI1.presentacion.MenuConsolaEstudiantes
```

Ejecutar las pruebas:

```powershell
java -cp . U2TI1.presentacion.PruebaCrudEstudiantes
java -cp . U2TI1.presentacion.PruebaPatrones
```

La prueba de patrones genera `reporte_ejemplo.pdf` en la carpeta de ejecucion.

## Evidencia de consola (PruebaPatrones, extracto)

```text
=== MEDIATOR: registrar (el control envia, el mediador reparte) ===
   Notificacion [REGISTRADO]: Se registro Torres Ana (ID L00434011)
   ...
=== ITERATOR: recorrido de todos ===
   1. Estudiante [ID=L00434011, ..., Promedio=19.00, Resultado=Aprobado]
   2. Estudiante [ID=L00434012, ..., Promedio=10.00, Resultado=No aprobado]
   3. Estudiante [ID=L00434013, ..., Promedio=14.00, Resultado=Aprobado]
=== ITERATOR: recorrido solo de aprobados ===
   1. Torres Ana
   2. Andrade Maria
   Aprobados encontrados: 2
=== ITERATOR: recorrido solo de reprobados ===
   1. Perez Luis
   Reprobados encontrados: 1
=== ITERATOR: reiniciar y volver a recorrer ===
   Primero otra vez: Torres Ana
=== MEDIATOR: estado de los colegas ===
   Colegas registrados en el mediador: 3
   Auditoria recibio: 5 avisos
   Notificacion recibio: 5 avisos
   Ultimo mensaje del mediador: Se elimino Andrade Maria (ID L00434013)
=== REPORTE PDF ===
   PDF generado en: ...\U2TI1\reporte_ejemplo.pdf
```

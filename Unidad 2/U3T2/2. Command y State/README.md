# CRUD de estudiantes — Command y State

Aplicación Java Swing en capas, sin dependencias externas. Permite registrar, listar,
buscar, actualizar y eliminar estudiantes, deshacer operaciones y consultar una
ventana de reportes exclusivamente de estudiantes **no aprobados**.

## Requisitos implementados

| Campo | Regla |
| --- | --- |
| ID | Obligatorio y único. L seguida de 8 dígitos, por ejemplo L00434011. No cambia al actualizar. Se recortan espacios y se convierte a mayúsculas. |
| Apellidos | Texto obligatorio. |
| Nombres | Texto obligatorio. |
| Email | Obligatorio, formato válido y dominio exacto `@espe.edu.ec`. Se recortan espacios y se convierte a minúsculas. |
| Nota P1, P2 y P3 | Decimales obligatorios, de 0 a 20 inclusive. La interfaz y la consola admiten punto o coma decimal. |
| Promedio | `(P1 + P2 + P3) / 3`, calculado con `BigDecimal`, dos decimales y redondeo `HALF_UP`. No editable. |
| Resultado | Aprobado cuando el promedio calculado es mayor o igual a 14.00; en caso contrario, No aprobado. No editable. |

El resultado se determina sobre el promedio redondeado mostrado: por ejemplo,
13.995 se redondea a 14.00 y corresponde a Aprobado. Las notas originales conservan
su precisión; el redondeo se aplica al promedio.

El formato institucional del ID se conserva por indicación del usuario, además de
las reglas de obligatoriedad y unicidad de la imagen de requisitos.

## Ejecutar en PowerShell

Desde esta carpeta, con un JDK 11 o superior instalado:

```powershell
$fuentes = Get-ChildItem -Path modelo, datos, logica, presentacion, pruebas -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d build $fuentes
java -cp build U2T2.presentacion.CRUDEstudiantesGUI
```

Alternativa por consola:

```powershell
java -cp build U2T2.presentacion.MenuConsolaEstudiantes
```

## Uso

1. Complete ID, apellidos, nombres, email y las tres notas; pulse **Registrar**.
2. El promedio y el resultado se muestran automáticamente al ingresar notas válidas.
3. Seleccione una fila para **Actualizar** o **Eliminar**. El ID queda bloqueado.
4. Pulse **Limpiar** para registrar otro estudiante.
5. Use el selector original para buscar por ID, apellidos, nombres o email. **Ver todos** quita el filtro.
6. **Deshacer** revierte la última operación exitosa, incluyendo notas y estado.
7. La tarjeta **Command** muestra el último comando, los contadores y **Deshacer**.
8. La tarjeta **State** muestra el estado del estudiante seleccionado, su promedio
   y su última transición. Los botones **Todos** y **No aprobados** filtran la tabla.
9. La pestaña **Reporte** muestra exclusivamente estudiantes no aprobados,
   independientemente de los filtros del CRUD. **Abrir ventana de reporte** permite
   consultar e imprimir el reporte en una ventana independiente.

## Pantallas de los patrones

La interfaz sigue las dos referencias visuales proporcionadas: encabezado oscuro,
navegación por pestañas, tarjetas separadas y colores para cada patrón.

- **CRUD completo:** formulario a la izquierda, estudiantes y traza de patrones
  al centro, y tarjetas Command, State y Reporte a la derecha. La traza identifica
  los comandos ejecutados, la intervención del control y las transiciones de estado.
- **Command:** pantalla propia con dos columnas: historial pendiente y traza real
  de ejecución/deshacer. **Deshacer último** modifica el mismo registro del CRUD.
  A la derecha aparecen **Qué hace**, **Ventaja (se ve aquí)** y
  **Desventaja (se ve aquí)**, con los contadores reales del historial.
- **State:** pantalla propia que separa estudiantes Aprobados y No aprobados,
  mostrando ID, nombres, promedio y clase concreta del estado. **Evaluar estados**
  actualiza la consulta de los datos actuales. A la derecha se explican su función,
  ventaja y desventaja, con el número de cambios entre estados observado en la sesión.
- **Reporte:** pantalla de consulta solo de no aprobados, con acceso a la ventana
  independiente de reporte e impresión. Si no hay registros, se indica explícitamente.

Cambiar de pestaña conserva los estudiantes y el historial. Las pantallas didácticas
muestran los objetos y operaciones del CRUD, sin insertar datos de ejemplo.
La ventana de reporte es modal y muestra los datos actuales al abrirla.
Las tablas permiten ordenar al pulsar los encabezados; las columnas se ajustan
al ancho disponible. El formulario y las tarjetas laterales tienen desplazamiento
vertical para pantallas pequeñas.

## Arquitectura y patrones

```text
modelo/Estudiante.java                    Contexto del patrón State
logica/state/EstadoAcademico.java          Contrato del estado
logica/state/Aprobado.java                 Estado concreto (promedio >= 14)
logica/state/NoAprobado.java               Estado concreto (promedio < 14)
logica/ControlEstudiante.java              Receptor de Command; CRUD, búsqueda y reporte
datos/RepositorioEstudiante.java           Colección en memoria y copias defensivas
logica/command/ComandoEstudiante.java      Contrato ejecutar/deshacer
logica/command/RegistrarEstudianteComando.java
logica/command/ActualizarEstudianteComando.java
logica/command/EliminarEstudianteComando.java
logica/command/InvocadorComandos.java      Pila de operaciones exitosas
presentacion/CRUDEstudiantesGUI.java       Formulario y acciones del CRUD
presentacion/ReporteNoAprobados.java       Ventana de reporte e impresión
presentacion/TablaEstudiantes.java         Tabla compartida no editable
presentacion/MenuConsolaEstudiantes.java   Interfaz alternativa
```

**Command:** los botones construyen comandos de registro, actualización o eliminación.
El invocador ejecuta cada comando y solo guarda los exitosos. Actualizar y eliminar
guardan una copia completa para deshacer; deshacer un registro elimina ese registro.
Los errores de validación no cambian datos ni añaden entradas al historial.

**State:** `Estudiante` mantiene un `EstadoAcademico` y le delega el nombre del
resultado y si está aprobado. Al actualizar las notas, recalcula el promedio y
pide al estado actual evaluar la transición. `NoAprobado` pasa a `Aprobado` al
alcanzar 14.00; `Aprobado` pasa a `NoAprobado` al bajar de 14.00. No existen
setters públicos del resultado o del promedio.

Se eliminaron los paquetes Observer y Strategy. La vista refresca la tabla
explícitamente después de ejecutar o deshacer un comando. La búsqueda es directa,
sin estrategias intercambiables. Los listeners habituales de Swing corresponden
al funcionamiento de la interfaz, no a un patrón Observer propio del dominio.

El almacenamiento continúa **en memoria**: al cerrar se pierden los registros.
El repositorio devuelve copias para que las consultas no puedan modificar registros
sin pasar por las operaciones de negocio.

## Verificación

Después de compilar:

```powershell
java -cp build U2T2.presentacion.PruebaCrudEstudiantes
java -cp build U2T2.presentacion.PruebaPatronesComportamiento
```

Las pruebas lanzan `AssertionError` si una regla falla. Cubren datos obligatorios,
ID inválido y duplicado, dominio institucional, límites de cada nota, precisión,
transiciones de estado, consultas, errores sin cambios parciales, historial,
deshacer y contenido del reporte.

La verificación de Swing se puede reproducir en un entorno con escritorio:

```powershell
java -cp build U2T2.pruebas.PruebaInterfazEstudiantes
```

Esta prueba abre y cierra ventanas con datos ficticios, comprueba los botones,
la selección tras ordenar, los cálculos, los campos no editables y el filtrado
del reporte, las pestañas independientes, el historial compartido y las transiciones
reflejadas en State al deshacer desde Command. Actualiza cinco capturas de evidencia.
No prueba la impresora física.

## Diagramas y evidencias

- `diagrama_command.puml`: participantes y relaciones de Command.
- `diagrama_state.puml`: contexto, contrato y estados concretos.
- `diagrama_patrones_comportamiento.puml`: arquitectura actual completa.
- `captura_gui.png`: CRUD completo con tarjetas y traza.
- `captura_command.png`: pantalla independiente de Command.
- `captura_state.png`: pantalla independiente de State.
- `captura_vista_reporte.png`: pestaña de no aprobados.
- `captura_reporte.png`: ventana independiente de reporte.

Los informes Word/PDF, diagramas y captura originales están conservados en
`documentacion/historico/`. Describen la versión anterior y no son documentación
vigente de esta implementación.

## Informe de la implementación

La documentación con el formato institucional de U3T2 está en `output/documentacion/Informe_U3T2_Command_State_G5.pdf`. Incluye requisitos, arquitectura, código, capturas, pruebas y trazabilidad. Los tres diagramas actuales se entregan en esa carpeta como `.puml`, `.png` y `.svg`. El paquete completo está en `output/Documentacion_U3T2_Command_State_G5.zip`.

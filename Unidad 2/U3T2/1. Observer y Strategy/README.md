# U3T2 - CRUD de estudiantes con Observer y Strategy

CRUD de estudiantes con ID ESPE, notas de tres parciales, promedio calculado y reportes de aprobados y no aprobados. Usa solo dos patrones de comportamiento: **Observer** y **Strategy**.

## Requisitos del estudiante

| Campo | Tipo | Regla |
|---|---|---|
| id | Texto | Obligatorio y único. Formato ESPE: L y 8 dígitos (ej. L00434011). No se puede modificar |
| apellidos | Texto | Obligatorio |
| nombres | Texto | Obligatorio |
| email | Texto | Obligatorio y solo institucional: usuario@espe.edu.ec |
| notaP1, notaP2, notaP3 | Decimal | Obligatorias, entre 0 y 20 |
| promedio | Decimal | Calculado: (notaP1 + notaP2 + notaP3) / 3, con 2 decimales. El usuario no lo edita |
| resultado | Texto | "Aprobado" si el promedio es mayor o igual a 14, en caso contrario "No aprobado" |

## Estructura

```
1. Observer y Strategy/
└── u3t2/
    ├── modelo/          Estudiante (calcula promedio y resultado), Resultado
    ├── datos/           RepositorioEstudiante (en memoria)
    ├── logica/
    │   ├── ControlEstudiante.java   sujeto de Observer y contexto de Strategy
    │   ├── observer/    TipoEventoEstudiante, EventoEstudiante, ObservadorEstudiante,
    │   │                SujetoEventosEstudiante, ObservadorAuditoriaEstudiante,
    │   │                ObservadorNotificacionEstudiante, ObservadorEstadisticasEstudiante
    │   └── strategy/    EstrategiaBusquedaEstudiante, BusquedaPorIdStrategy,
    │                    BusquedaPorApellidoStrategy, EstrategiaReporte,
    │                    ReporteAprobadosStrategy, ReporteNoAprobadosStrategy, Reporte
    └── presentacion/    CRUDEstudiantesGUI, DatosIniciales, PruebaPatronesObserverStrategy
```

## Cómo se aplican los patrones

**Observer.** `ControlEstudiante` es el sujeto. Cada vez que se registra, actualiza o elimina un estudiante, crea un `EventoEstudiante` y llama a `notificarObservadores()`. Hay cuatro suscritos:

| Observador | Qué hace con el aviso |
|---|---|
| ObservadorAuditoriaEstudiante | Anota el evento con la hora en una bitácora |
| ObservadorNotificacionEstudiante | Imprime el aviso en la consola |
| ObservadorEstadisticasEstudiante | Lleva la cuenta de aprobados, no aprobados y el promedio general |
| La ventana (Vista) | Refresca la tabla y vuelve a armar el reporte abierto |

**Strategy.** `ControlEstudiante` es el contexto de dos familias de estrategias y guarda una de cada una.

Búsqueda: `buscarEstudiantes(texto)` siempre llama a `estrategiaBusqueda.buscar(lista, texto)`.

| Estrategia | Busca |
|---|---|
| BusquedaPorIdStrategy | El ID completo o una parte (ej. 434) |
| BusquedaPorApellidoStrategy | Una parte de los apellidos, sin importar mayúsculas ni tildes (trivino encuentra a Triviño) |

Reporte: `generarReporte()` siempre llama a `estrategiaReporte.seleccionar(lista)` y la estrategia decide qué estudiantes entran y en qué orden:

| Estrategia | Selecciona | Orden |
|---|---|---|
| ReporteAprobadosStrategy | Promedio mayor o igual a 14 | Del mejor promedio al menor |
| ReporteNoAprobadosStrategy | Promedio menor a 14 | Del promedio más bajo al más alto |

Cada reporte muestra cuántos estudiantes entran del total, el porcentaje, el promedio del grupo y el promedio más alto y más bajo. Se puede exportar a `reporte_aprobados.txt` o `reporte_no_aprobados.txt`.

## Interfaz

| Pestaña | Qué se ve |
|---|---|
| CRUD completo | Formulario (el promedio y el resultado se calculan mientras se escriben las notas), buscador por ID o por apellido, tabla, traza de patrones y tarjetas de Observer y Strategy que se encienden cuando actúan |
| Observer | Los cuatro observadores con lo que recibió cada uno y la casilla "Suscrito" para quitarlos o ponerlos en vivo |
| Strategy | Las dos búsquedas con el mismo texto y los dos reportes con la misma lista, lado a lado |
| Reportes | Reporte de aprobados y reporte de no aprobados por separado, con su resumen y el botón para exportar |

## Datos iniciales

Al abrir el programa se cargan 5 estudiantes (`DatosIniciales`). Se registran con el mismo método del CRUD, así pasan por las validaciones y los observadores reciben el aviso de cada uno. Quedan 3 aprobados y 2 no aprobados.

## Ejecución

Desde PowerShell, en la carpeta `1. Observer y Strategy`:

```powershell
javac -d out (Get-ChildItem "u3t2" -Recurse -Filter *.java | Select-Object -ExpandProperty FullName)
java -cp out u3t2.presentacion.CRUDEstudiantesGUI
```

Prueba por consola (usa datos de prueba):

```powershell
java -cp out u3t2.presentacion.PruebaPatronesObserverStrategy
```

## Diagramas e informe

| Archivo | Contenido |
|---|---|
| diagrama_clases_u3t2.png / .puml | Diagrama de clases completo con las capas y los dos patrones |
| diagrama_observer.png / .puml | Clases del patrón Observer |
| diagrama_strategy.png / .puml | Clases del patrón Strategy (búsqueda y reporte) |
| captura_gui.png | Interfaz al abrir el programa, con los 5 estudiantes cargados |
| Informe_U3T2_Observer_Strategy_G5.docx / .pdf | Informe con el diagrama de clases, capturas de la ejecución, cómo se implementó cada patrón, conclusiones y recomendaciones |

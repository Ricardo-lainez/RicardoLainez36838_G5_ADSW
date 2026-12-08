# U3T2 - Patrones de comportamiento

CRUD de estudiantes con calificaciones (ID ESPE, apellidos, nombres, email, tres notas, promedio y resultado calculados) implementado en tres prototipos, cada uno con dos patrones de comportamiento.

| Carpeta | Patrones | Contenido |
|---|---|---|
| 1. Observer y Strategy | Observer, Strategy | CRUD con avisos a cuatro observadores, búsqueda por ID o apellido y reportes de aprobados y no aprobados por separado |
| 2. Command y State | Command, State | CRUD con deshacer, resultado académico como estado (Aprobado o NoAprobado) y reporte de no aprobados |
| 3. Iterator y Mediator | Iterator, Mediator | CRUD con recorridos de todos, aprobados y reprobados, comunicación por mediador y reporte en PDF |

## Informe

`Informe_U3T2_Patrones_Comportamiento_G5.pdf` reúne los seis patrones en un solo documento. Para cada patrón incluye qué es, el problema que resuelve en el CRUD, sus participantes, el diagrama PlantUML, el código donde se incorporó y capturas de la ejecución. También tiene el modelo de clases de cada prototipo, una comparación de los seis patrones, las diferencias entre los prototipos, los comandos de ejecución, el código PlantUML de los diagramas, conclusiones y recomendaciones.

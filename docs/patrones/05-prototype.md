# Prototype (Prototipo)

![Infografía](../infografias/05-prototype.png)

## Definición
Especifica los tipos de objetos a crear mediante una instancia prototípica y crea nuevos objetos copiando ese prototipo.

## Caso de uso en el proyecto
**Listas de mantenimiento para varios laboratorios.** Se parte de una plantilla y se clona para cada laboratorio.

## Roles
| Rol | Clase |
|-----|-------|
| Prototipo | `Prototipo<T>` (interfaz con `clonar()`) |
| Prototipos concretos | `ChecklistMantenimiento`, `TareaMantenimiento` |
| Registro de prototipos | `RegistroPlantillas` (entrega siempre una copia) |

Archivos: `src/main/java/mx/edu/soporte/patrones/prototype/`

## Copia superficial vs profunda
- `clonar()`: **profunda**, copia también cada tarea; la copia es independiente.
- `clonarSuperficial()`: solo con fines didácticos; comparte las tareas, por lo que completar una en la copia también la completa en el original.

Se usa una interfaz propia en lugar de `Cloneable` porque esta no declara `clone()` y obliga a usar casting y excepciones.

## Diagrama
![UML](../uml/05-prototype-clases.png)

## Pruebas
Clon distinto pero igual, independencia profunda, contaminación superficial, plantilla intacta, copias nuevas, registro con copias y plantilla inexistente. Archivo: `PruebasPrototype.java`.

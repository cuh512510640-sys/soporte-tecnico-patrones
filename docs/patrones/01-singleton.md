# Singleton (Instancia única)

![Infografía](../infografias/01-singleton.png)

## Definición
Garantiza que una clase tenga una única instancia y proporciona un punto de acceso global a ella.

## Caso de uso en el proyecto
**Configuración y bitácora únicas del sistema.** Todos los módulos deben compartir los mismos parámetros (prefijo de folios, tiempos límite por prioridad) y escribir en una sola bitácora.

## Clases
| Clase | Variante | Descripción |
|-------|----------|-------------|
| `ConfiguracionSistema` | Doble verificación (`volatile` + `synchronized`) | Parámetros institucionales y horas límite por prioridad |
| `BitacoraEventos` | Inicialización bajo demanda (clase interna) | Registro único de eventos, seguro entre hilos |

Archivos: `src/main/java/mx/edu/soporte/patrones/singleton/`

## Diagrama
![UML](../uml/01-singleton-clases.png)

## Cómo se usa
```java
ConfiguracionSistema config = ConfiguracionSistema.obtenerInstancia();
int horas = config.obtenerHorasLimite(Prioridad.ALTA);
BitacoraEventos.obtenerInstancia().registrar("Recepción", "Turno abierto");
```

## Pruebas
Misma instancia, seguridad con 20 hilos (el constructor se ejecuta una sola vez), estado compartido, validación de horas y bitácora de solo lectura. Archivo: `PruebasSingleton.java`.

## Ventajas y desventajas
- Ventajas: una sola instancia, acceso controlado, creación perezosa.
- Desventajas: estado global, cuidado con hilos, pruebas más difíciles si se abusa.

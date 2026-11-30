# Abstract Factory (Fábrica abstracta)

![Infografía](../infografias/03-abstract-factory.png)

## Definición
Proporciona una interfaz para crear familias de objetos relacionados o dependientes sin especificar sus clases concretas.

## Caso de uso en el proyecto
**Herramientas de soporte según el sistema operativo del laboratorio.** Un técnico recibe un juego completo y compatible: diagnóstico, acceso remoto y mantenimiento.

## Roles
| Rol | Clase |
|-----|-------|
| Fábrica abstracta | `FabricaHerramientasSoporte` |
| Fábricas concretas | `FabricaWindows`, `FabricaLinux` |
| Productos abstractos | `Diagnostico`, `AccesoRemoto`, `Mantenimiento` |
| Productos concretos | `...Windows` (RDP, `sfc /scannow`) y `...Linux` (SSH, `journalctl`) |
| Cliente | `TecnicoSoporte` (solo conoce las interfaces) |

Archivos: `src/main/java/mx/edu/soporte/patrones/abstractfactory/`

> Las herramientas son **simuladas**: devuelven texto con el comando que se ejecutaría; no ejecutan nada en el equipo.

## Diagrama
![UML](../uml/03-abstract-factory-clases.png)

## Pruebas
Cada fábrica produce solo productos de su familia (`obtenerSistema()`), protocolos distintos, productos nuevos en cada llamada y un técnico que funciona con ambas fábricas. Archivo: `PruebasAbstractFactory.java`.

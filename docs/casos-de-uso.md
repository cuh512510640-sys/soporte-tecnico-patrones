# Casos de uso

![Casos de uso](uml/07-casos-de-uso.png)

| # | Caso de uso | Patrón | Clase que lo demuestra |
|---|-------------|--------|------------------------|
| 1 | Configuración y bitácora únicas | Singleton | `CasoUsoSingleton` |
| 2 | Avisar al solicitante por su canal preferido | Factory Method | `CasoUsoFactoryMethod` |
| 3 | Herramientas de soporte según el sistema operativo | Abstract Factory | `CasoUsoAbstractFactory` |
| 4 | Registrar una solicitud de soporte | Builder | `CasoUsoBuilder` |
| 5 | Listas de mantenimiento para varios laboratorios | Prototype | `CasoUsoPrototype` |
| 6 | Mantenimiento preventivo de principio a fin (los 5 patrones) | Todos | `CasoUsoIntegrado` |

## Secuencia del caso integrado
![Secuencia](uml/08-secuencia-caso-integrado.png)

## Arquitectura
![Paquetes](uml/06-paquetes-arquitectura.png)

# Builder (Constructor)

![Infografía](../infografias/04-builder.png)

## Definición
Separa la construcción de un objeto complejo de su representación, de modo que el mismo proceso de construcción pueda crear distintas representaciones.

## Caso de uso en el proyecto
**Registrar una solicitud de soporte** con muchos datos (algunos opcionales) y reglas de validación.

## Roles
| Rol | Clase |
|-----|-------|
| Producto | `SolicitudSoporte` (constructor de acceso de paquete) |
| Constructor | `ConstructorSolicitud` (interfaz fluida + `construir()`) |
| Director | `DirectorSolicitudes` (3 recetas) |

Archivos: `src/main/java/mx/edu/soporte/patrones/builder/`

## Reglas de negocio validadas en `construir()`
- Solicitante, laboratorio, tipo y descripción (mínimo 10 caracteres) son obligatorios.
- El contacto debe coincidir con el canal: correo válido o celular de 10 dígitos para SMS.
- Un mantenimiento preventivo no puede tener prioridad crítica.
- Se reportan **todos** los errores juntos.

## Diagrama
![UML](../uml/04-builder-clases.png)

## Cómo se usa
```java
SolicitudSoporte s = new ConstructorSolicitud()
        .solicitante("Pedro Núñez").contacto("pedro@centro.edu.mx")
        .laboratorio("Laboratorio 2").tipo(TipoIncidencia.SOFTWARE)
        .descripcion("El compilador de Java no se encuentra.")
        .construir();
```

## Pruebas
Valores por defecto, opcionales, folios únicos, errores múltiples, coherencia de contacto, regla del preventivo, recetas del director y reinicio. Archivo: `PruebasBuilder.java`.

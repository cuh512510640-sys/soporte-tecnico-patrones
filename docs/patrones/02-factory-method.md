# Factory Method (Método fábrica)

![Infografía](../infografias/02-factory-method.png)

## Definición
Define una interfaz para crear un objeto, pero deja que las subclases decidan qué clase concreta instanciar.

## Caso de uso en el proyecto
**Avisar al solicitante por su canal preferido** (correo, SMS o aplicación móvil) cuando cambia el estado de su solicitud.

## Roles
| Rol | Clase |
|-----|-------|
| Producto | `CanalNotificacion` (interfaz) |
| Productos concretos | `CanalCorreo`, `CanalSms`, `CanalAplicacion` |
| Creador | `Notificador` (clase abstracta con el método fábrica `crearCanal()`) |
| Creadores concretos | `NotificadorCorreo`, `NotificadorSms`, `NotificadorAplicacion` |

Archivos: `src/main/java/mx/edu/soporte/patrones/factorymethod/`

## Diagrama
![UML](../uml/02-factory-method-clases.png)

## Cómo extenderlo
Para agregar WhatsApp: crear `CanalWhatsapp` y `NotificadorWhatsapp`. No se modifica ninguna clase existente.

## Pruebas
Cada creador fabrica su canal, envío por correo y SMS, recorte a 160 caracteres, rechazo de destinatarios inválidos y registro en bitácora. Archivo: `PruebasFactoryMethod.java`.

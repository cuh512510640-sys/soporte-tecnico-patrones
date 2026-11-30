# Especificación del flujo agéntico

Documento de entrada del flujo (desarrollo guiado por especificaciones).

## Objetivo
Construir casos de uso en Java que pongan en práctica los 5 patrones de diseño creacionales,
con la temática del proyecto: **sistema de gestión de soporte técnico para laboratorios de informática**.

## Requisitos de entrega
| # | Requisito | Verificación |
|---|-----------|--------------|
| 1 | 5 patrones: Singleton, Factory Method, Abstract Factory, Builder, Prototype | Un paquete por patrón en `src/main/java/mx/edu/soporte/patrones/` |
| 2 | Un caso de uso por patrón + uno integrado | Paquete `casosdeuso` |
| 3 | Código probado | `scripts/probar.sh` termina sin fallos (40 pruebas) |
| 4 | Código comentado, variables y textos en español | Revisión del agente Revisor |
| 5 | Carpetas organizadas | Estructura descrita en `README.md` |
| 6 | Diagramas UML | `docs/uml/` (9 diagramas, fuente `.puml` + `.png`) |
| 7 | Documentación `.md` y `README.md` | `README.md` y `docs/patrones/*.md` |
| 8 | Infografía por patrón en la carpeta de documentación | `docs/infografias/` |
| 9 | Repositorio Git | Historial de commits incluido |

## Criterios de aceptación
- `scripts/compilar.sh` compila sin errores ni advertencias.
- `scripts/probar.sh` reporta 0 pruebas fallidas.
- `scripts/ejecutar.sh` muestra los 6 casos de uso sin excepciones.

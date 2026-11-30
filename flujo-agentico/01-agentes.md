# Agentes del flujo

Cada agente tiene una responsabilidad, una entrada y una salida verificable.

| Agente | Responsabilidad | Entrada | Salida |
|--------|-----------------|---------|--------|
| **Planificador** | Elegir un caso de uso por patrón y diseñar las clases | `00-especificacion.md` | Lista de clases y casos de uso |
| **Programador** | Escribir o corregir el código Java comentado en español | Diseño del Planificador | Código en `src/main/java` y `src/test/java` |
| **Probador** | Compilar y ejecutar las pruebas; reportar fallos al Programador | Código | Reporte de `scripts/probar.sh` |
| **Documentador** | Generar UML, infografías y archivos `.md` | Código aprobado | `docs/`, `README.md` |
| **Revisor** | Comprobar comentarios, idioma, estructura y criterios de aceptación | Todo el repositorio | Aprobación o lista de correcciones |

## Compuertas de calidad
1. **Compilación**: si falla, vuelve al Programador.
2. **Pruebas**: si alguna falla, vuelve al Programador.
3. **Ejecución de casos de uso**: no debe lanzar excepciones.
4. **Revisión final**: el Revisor valida los criterios de la especificación.

El script `flujo-agentico/ejecutar_flujo.sh` automatiza las compuertas 1 a 3 y la generación de la documentación visual.

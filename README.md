# Patrones de diseño creacionales en Java

**Sistema de gestión de soporte técnico para laboratorios de informática.**
Proyecto que pone en práctica los 5 patrones de diseño creacionales con casos de uso del soporte técnico de un centro universitario. Todo el código, los comentarios, las variables y los textos están en español.

| Patrón | Caso de uso | Clases principales |
|--------|-------------|--------------------|
| Singleton | Configuración y bitácora únicas | `ConfiguracionSistema`, `BitacoraEventos` |
| Factory Method | Avisos por correo, SMS o aplicación | `Notificador` y subclases, `CanalNotificacion` |
| Abstract Factory | Herramientas por sistema operativo | `FabricaWindows`, `FabricaLinux`, `TecnicoSoporte` |
| Builder | Registro de solicitudes | `ConstructorSolicitud`, `DirectorSolicitudes` |
| Prototype | Listas de mantenimiento clonadas | `ChecklistMantenimiento`, `RegistroPlantillas` |

## Requisitos
- JDK 17 o superior (`java -version`)
- Python 3 con Pillow y matplotlib, y Graphviz (**solo** para regenerar UML e infografías)

## Cómo compilar, probar y ejecutar
Linux / macOS / Git Bash:
```bash
./scripts/compilar.sh          # compila código y pruebas hacia la carpeta out/
./scripts/probar.sh            # ejecuta las 40 pruebas automáticas
./scripts/ejecutar.sh          # ejecuta los 6 casos de uso
./scripts/ejecutar.sh builder  # solo uno: singleton | factory-method | abstract-factory | builder | prototype | integrado
```
Windows (CMD o PowerShell), desde la raíz del proyecto:
```bat
mkdir out\main out\test
dir /s /b src\main\java\*.java > fuentes.txt
javac -encoding UTF-8 -d out\main @fuentes.txt
dir /s /b src\test\java\*.java > pruebas.txt
javac -encoding UTF-8 -cp out\main -d out\test @pruebas.txt
java -Dfile.encoding=UTF-8 -cp out\main;out\test mx.edu.soporte.pruebas.EjecutorPruebas
java -Dfile.encoding=UTF-8 -cp out\main mx.edu.soporte.Principal
```
Flujo completo (compila, prueba, ejecuta y regenera la documentación visual): `./flujo-agentico/ejecutar_flujo.sh`

## Estructura de archivos
```
soporte-tecnico-patrones/
├── README.md                        Este archivo
├── .gitignore
├── src/
│   ├── main/java/mx/edu/soporte/
│   │   ├── Principal.java           Punto de entrada (menú de casos de uso)
│   │   ├── modelo/                  Enumeraciones compartidas (Prioridad, TipoIncidencia, ...)
│   │   ├── patrones/
│   │   │   ├── singleton/           ConfiguracionSistema, BitacoraEventos
│   │   │   ├── factorymethod/       Notificador (+3 subclases), CanalNotificacion (+3 canales)
│   │   │   ├── abstractfactory/     Fábrica abstracta, 2 fábricas, 3 productos x 2 familias, TecnicoSoporte
│   │   │   ├── builder/             SolicitudSoporte, ConstructorSolicitud, DirectorSolicitudes
│   │   │   └── prototype/           Prototipo, ChecklistMantenimiento, TareaMantenimiento, RegistroPlantillas
│   │   └── casosdeuso/              6 casos de uso (uno por patrón + integrado)
│   └── test/java/mx/edu/soporte/pruebas/
│                                    Pruebas automáticas (40) y mini marco de pruebas sin dependencias
├── docs/
│   ├── patrones/                    Un .md por patrón (definición, roles, uso, pruebas)
│   ├── infografias/                 Infografía por patrón + resumen comparativo (.png)
│   ├── uml/                         9 diagramas: fuente .puml editable + imagen .png
│   ├── casos-de-uso.md              Casos de uso, arquitectura y secuencia
│   └── flujo-agentico.md            Resumen del flujo agéntico
├── flujo-agentico/                  Especificación, agentes, bitácora y script con compuertas de calidad
├── herramientas/                    Scripts Python que generan los UML y las infografías
└── scripts/                         compilar.sh, probar.sh, ejecutar.sh
```

## Documentación
- Patrones: [Singleton](docs/patrones/01-singleton.md) · [Factory Method](docs/patrones/02-factory-method.md) · [Abstract Factory](docs/patrones/03-abstract-factory.md) · [Builder](docs/patrones/04-builder.md) · [Prototype](docs/patrones/05-prototype.md)
- [Casos de uso, arquitectura y secuencia](docs/casos-de-uso.md)
- [Flujo agéntico](docs/flujo-agentico.md)

## Infografías (definición conceptual de cada patrón)
Carpeta [`docs/infografias/`](docs/infografias/): `00-resumen-patrones-creacionales.png`, `01-singleton.png`, `02-factory-method.png`, `03-abstract-factory.png`, `04-builder.png`, `05-prototype.png`.

![Resumen](docs/infografias/00-resumen-patrones-creacionales.png)

## Diagramas UML
| Diagrama | Archivo |
|----------|---------|
| Clases de cada patrón | `docs/uml/01` a `05-*-clases` |
| Paquetes (arquitectura) | `docs/uml/06-paquetes-arquitectura` |
| Casos de uso | `docs/uml/07-casos-de-uso` |
| Secuencia del caso integrado | `docs/uml/08-secuencia-caso-integrado` |
| Actividades del flujo agéntico | `docs/uml/09-flujo-agentico-actividades` |

Los `.puml` se pueden abrir en <https://www.plantuml.com> o en cualquier editor compatible con PlantUML.

## Pruebas
40 pruebas automáticas (6 clases) que cubren cada patrón y la integración. Se ejecutan con un mini marco propio (`@Prueba`, `Afirmaciones`, `EjecutorPruebas`) para que el proyecto funcione solo con el JDK, sin descargar librerías. El ejecutor termina con código 1 si alguna falla.

## Decisiones de diseño
- Las herramientas de soporte (Abstract Factory) y los envíos (Factory Method) son **simulados**: devuelven texto, no ejecutan comandos ni envían mensajes reales.
- Prototype usa una interfaz propia `Prototipo<T>` en lugar de `Cloneable`.
- Los identificadores de Java no llevan acentos (por compatibilidad); los textos y comentarios sí.

## Subir al repositorio
El proyecto ya trae un repositorio Git con commits. Para publicarlo:
```bash
git remote add origin https://github.com/TU-USUARIO/soporte-tecnico-patrones.git
git branch -M main
git push -u origin main
```

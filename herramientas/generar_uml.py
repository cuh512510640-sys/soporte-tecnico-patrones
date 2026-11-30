#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Generador de diagramas UML del proyecto.

A partir de una descripción única (en este archivo) produce, dentro de docs/uml/:
  - el código fuente PlantUML (.puml): editable y compatible con https://plantuml.com
  - la imagen (.png) lista para insertar en documentos.

Diagramas generados:
  01..05  Diagramas de clases de cada patrón creacional
  06      Diagrama de paquetes (arquitectura)
  07      Diagrama de casos de uso
  08      Diagrama de secuencia del caso de uso integrado
  09      Diagrama de actividades del flujo agéntico

Uso:   python3 herramientas/generar_uml.py
Requiere: Graphviz (comando "dot") y matplotlib
"""

import os
import subprocess

import matplotlib
matplotlib.use("Agg")  # sin ventana: solo genera archivos
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CARPETA = os.path.join(RAIZ, "docs", "uml")
FUENTE = "DejaVu Sans"


# ----------------------------------------------------------------------------
# Utilidades comunes
# ----------------------------------------------------------------------------
def esc(texto):
    """Escapa caracteres especiales para etiquetas HTML de Graphviz."""
    return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def guardar(nombre, puml, dot=None):
    """Guarda el .puml y, si hay código DOT, genera el .png con Graphviz."""
    ruta_puml = os.path.join(CARPETA, nombre + ".puml")
    with open(ruta_puml, "w", encoding="utf-8") as archivo:
        archivo.write(puml)
    if dot is not None:
        ruta_png = os.path.join(CARPETA, nombre + ".png")
        subprocess.run(["dot", "-Tpng", "-Gdpi=130", "-o", ruta_png],
                       input=dot.encode("utf-8"), check=True)
    print("Generado:", nombre)


# ----------------------------------------------------------------------------
# Diagramas de clases
# ----------------------------------------------------------------------------
def miembro_html(texto):
    """Convierte un miembro UML a HTML (subrayado si es static, cursiva si es abstract)."""
    estatico = "{static}" in texto
    abstracto = "{abstract}" in texto
    limpio = esc(texto.replace("{static}", "").replace("{abstract}", "").strip())
    if estatico:
        limpio = "<u>" + limpio + "</u>"
    if abstracto:
        limpio = "<i>" + limpio + "</i>"
    return limpio


def nodo_clase(c, color):
    """Genera el nodo DOT (tabla HTML) de una clase UML."""
    tipo = c.get("tipo", "clase")
    estereotipo = {"interfaz": "«interface»", "abstracta": "«abstract»", "enum": "«enumeration»"}.get(tipo, "")
    nombre = esc(c["nombre"])
    if tipo == "abstracta":
        nombre = "<i>" + nombre + "</i>"
    cabecera = (estereotipo + "<br/>" if estereotipo else "") + "<b>" + nombre + "</b>"
    color_fondo = c.get("color", color)
    filas = [f'<tr><td bgcolor="{color_fondo}" cellpadding="6"><font color="white">{cabecera}</font></td></tr>']
    for seccion in ("atributos", "metodos"):
        items = c.get(seccion, [])
        if items:
            filas.append("<hr/>")
            texto = '<br align="left"/>'.join(miembro_html(i) for i in items) + '<br align="left"/>'
            filas.append(f'<tr><td align="left" balign="left" cellpadding="5"><font point-size="10">{texto}</font></td></tr>')
        elif seccion == "atributos" and tipo in ("clase", "abstracta") and c.get("metodos"):
            pass
    return (f'  {c["id"]} [shape=plain, label=<<table border="1" cellborder="0" cellspacing="0" '
            f'color="#334155" bgcolor="white">{"".join(filas)}</table>>];\n')


def arista_dot(r):
    """Convierte una relación UML a una arista DOT."""
    tipo = r["tipo"]
    a, b = r["de"], r["a"]
    etiqueta = f', label="{r["texto"]}", fontsize=10, fontname="{FUENTE}"' if r.get("texto") else ""
    mult = ""
    if r.get("mult_a"):
        mult += f', headlabel="{r["mult_a"]}", labeldistance=1.6, fontsize=10'
    if r.get("mult_de"):
        mult += f', taillabel="{r["mult_de"]}", labeldistance=1.6, fontsize=10'
    if tipo == "herencia":      # el padre arriba: arista padre -> hijo con la punta en el padre
        return f'  {b} -> {a} [dir=back, arrowtail=empty, color="#334155"{etiqueta}];\n'
    if tipo == "realizacion":
        return f'  {b} -> {a} [dir=back, arrowtail=empty, style=dashed, color="#334155"{etiqueta}];\n'
    if tipo == "asociacion":
        return f'  {a} -> {b} [arrowhead=vee, color="#334155"{etiqueta}{mult}];\n'
    if tipo == "dependencia":
        return f'  {a} -> {b} [arrowhead=vee, style=dashed, color="#475569"{etiqueta}{mult}];\n'
    if tipo == "composicion":
        return f'  {a} -> {b} [dir=back, arrowtail=diamond, color="#334155"{etiqueta}{mult}];\n'
    if tipo == "agregacion":
        return f'  {a} -> {b} [dir=back, arrowtail=odiamond, color="#334155"{etiqueta}{mult}];\n'
    raise ValueError(tipo)


def arista_puml(r):
    """Convierte una relación UML a una línea PlantUML."""
    tipo = r["tipo"]
    a, b = r["de"], r["a"]
    texto = f' : {r["texto"]}' if r.get("texto") else ""
    ma = f' "{r["mult_de"]}"' if r.get("mult_de") else ""
    mb = f' "{r["mult_a"]}"' if r.get("mult_a") else ""
    if tipo == "herencia":
        return f"{b} <|-- {a}{texto}\n"
    if tipo == "realizacion":
        return f"{b} <|.. {a}{texto}\n"
    if tipo == "asociacion":
        return f"{a}{ma} --> {mb} {b}{texto}\n"
    if tipo == "dependencia":
        return f"{a}{ma} ..> {mb} {b}{texto}\n"
    if tipo == "composicion":
        return f"{a}{ma} *-- {mb} {b}{texto}\n"
    if tipo == "agregacion":
        return f"{a}{ma} o-- {mb} {b}{texto}\n"
    raise ValueError(tipo)


def clase_puml(c):
    """Genera el bloque PlantUML de una clase."""
    palabra = {"interfaz": "interface", "abstracta": "abstract class", "enum": "enum"}.get(c.get("tipo", "clase"), "class")
    lineas = [f'{palabra} {c["id"]} as "{c["nombre"]}" {{']
    for a in c.get("atributos", []):
        lineas.append("  " + a)
    if c.get("atributos") and c.get("metodos"):
        lineas.append("  --")
    for m in c.get("metodos", []):
        lineas.append("  " + m)
    lineas.append("}")
    return "\n".join(lineas) + "\n"


def diagrama_clases(nombre, titulo, color, clases, relaciones, direccion="TB", separacion=0.6, grupos=None):
    """Construye y guarda un diagrama de clases (PlantUML + PNG)."""
    # --- PlantUML ---
    puml = f"@startuml\ntitle {titulo}\nskinparam classAttributeIconSize 0\nskinparam shadowing false\n"
    puml += "skinparam defaultFontName DejaVu Sans\n"
    for c in clases:
        puml += clase_puml(c)
    for r in relaciones:
        puml += arista_puml(r)
    puml += "@enduml\n"
    # --- DOT ---
    dot = (f'digraph G {{\n  rankdir={direccion};\n  labelloc=t; fontsize=18; fontname="{FUENTE}";\n'
           f'  label="{titulo}";\n  nodesep={separacion}; ranksep=0.8; pad=0.4; bgcolor="white";\n'
           f'  node [fontname="{FUENTE}"]; edge [fontname="{FUENTE}"];\n')
    agrupados = set()
    for indice, (etiqueta, color_grupo, ids) in enumerate(grupos or []):
        dot += (f'  subgraph cluster_{indice} {{ label="{etiqueta}"; fontsize=13; style="rounded,dashed"; '
                f'color="{color_grupo}"; fontcolor="{color_grupo}";\n')
        for c in clases:
            if c["id"] in ids:
                dot += "  " + nodo_clase(c, color)
                agrupados.add(c["id"])
        dot += "  }\n"
    for c in clases:
        if c["id"] not in agrupados:
            dot += nodo_clase(c, color)
    for r in relaciones:
        dot += arista_dot(r)
    dot += "}\n"
    guardar(nombre, puml, dot)


def generar_clases():
    """Define y genera los cinco diagramas de clases (uno por patrón)."""
    # ---------------- 1. SINGLETON ----------------
    diagrama_clases(
        "01-singleton-clases", "Patrón Singleton: ConfiguracionSistema y BitacoraEventos", "#7C3AED",
        [
            {"id": "ConfiguracionSistema", "nombre": "ConfiguracionSistema",
             "atributos": ["- {static} instancia : ConfiguracionSistema  «volatile»",
                           "- {static} vecesCreada : AtomicInteger",
                           "- nombreCentro : String", "- correoSoporte : String",
                           "- prefijoFolio : String", "- horasLimite : Map<Prioridad, Integer>"],
             "metodos": ["- ConfiguracionSistema()", "+ {static} obtenerInstancia() : ConfiguracionSistema",
                         "+ {static} obtenerVecesCreada() : int",
                         "+ obtenerHorasLimite(prioridad : Prioridad) : int",
                         "+ establecerHorasLimite(prioridad : Prioridad, horas : int)"]},
            {"id": "BitacoraEventos", "nombre": "BitacoraEventos",
             "atributos": ["- registros : List<String>"],
             "metodos": ["- BitacoraEventos()", "+ {static} obtenerInstancia() : BitacoraEventos",
                         "+ registrar(modulo : String, mensaje : String)",
                         "+ obtenerRegistros() : List<String>", "+ contarRegistros() : int", "+ limpiar()"]},
            {"id": "Contenedor", "nombre": "BitacoraEventos.Contenedor",
             "atributos": ["- {static} INSTANCIA : BitacoraEventos"], "color": "#A78BFA"},
            {"id": "Prioridad", "nombre": "Prioridad", "tipo": "enum",
             "atributos": ["BAJA", "MEDIA", "ALTA", "CRITICA"], "color": "#64748B"},
            {"id": "ConstructorSolicitud", "nombre": "ConstructorSolicitud", "color": "#64748B"},
            {"id": "Notificador", "nombre": "Notificador", "tipo": "abstracta", "color": "#64748B"},
        ],
        [
            {"tipo": "asociacion", "de": "ConfiguracionSistema", "a": "ConfiguracionSistema", "texto": "única instancia"},
            {"tipo": "composicion", "de": "BitacoraEventos", "a": "Contenedor", "texto": "crea la instancia"},
            {"tipo": "dependencia", "de": "ConfiguracionSistema", "a": "Prioridad", "texto": "usa"},
            {"tipo": "dependencia", "de": "ConstructorSolicitud", "a": "ConfiguracionSistema", "texto": "prefijo de folio"},
            {"tipo": "dependencia", "de": "Notificador", "a": "ConfiguracionSistema", "texto": "horas límite"},
            {"tipo": "dependencia", "de": "Notificador", "a": "BitacoraEventos", "texto": "registrar()"},
            {"tipo": "dependencia", "de": "ConstructorSolicitud", "a": "BitacoraEventos", "texto": "registrar()"},
        ], direccion="TB")

    # ---------------- 2. FACTORY METHOD ----------------
    diagrama_clases(
        "02-factory-method-clases", "Patrón Factory Method: notificaciones por canal", "#2563EB",
        [
            {"id": "Notificador", "nombre": "Notificador", "tipo": "abstracta",
             "metodos": ["# {abstract} crearCanal() : CanalNotificacion   «método fábrica»",
                         "+ notificarCambioEstado(solicitud : SolicitudSoporte) : String",
                         "+ obtenerNombreCanal() : String"]},
            {"id": "NotificadorCorreo", "nombre": "NotificadorCorreo", "metodos": ["# crearCanal() : CanalNotificacion"]},
            {"id": "NotificadorSms", "nombre": "NotificadorSms", "metodos": ["# crearCanal() : CanalNotificacion"]},
            {"id": "NotificadorAplicacion", "nombre": "NotificadorAplicacion", "metodos": ["# crearCanal() : CanalNotificacion"]},
            {"id": "CanalNotificacion", "nombre": "CanalNotificacion", "tipo": "interfaz", "color": "#475569",
             "metodos": ["+ obtenerNombre() : String", "+ enviar(destinatario, asunto, mensaje : String) : String"]},
            {"id": "CanalCorreo", "nombre": "CanalCorreo", "color": "#475569"},
            {"id": "CanalSms", "nombre": "CanalSms", "color": "#475569",
             "atributos": ["- {static} LIMITE_CARACTERES : int = 160"]},
            {"id": "CanalAplicacion", "nombre": "CanalAplicacion", "color": "#475569"},
            {"id": "SolicitudSoporte", "nombre": "SolicitudSoporte", "color": "#94A3B8"},
        ],
        [
            {"tipo": "herencia", "de": "NotificadorCorreo", "a": "Notificador"},
            {"tipo": "herencia", "de": "NotificadorSms", "a": "Notificador"},
            {"tipo": "herencia", "de": "NotificadorAplicacion", "a": "Notificador"},
            {"tipo": "realizacion", "de": "CanalCorreo", "a": "CanalNotificacion"},
            {"tipo": "realizacion", "de": "CanalSms", "a": "CanalNotificacion"},
            {"tipo": "realizacion", "de": "CanalAplicacion", "a": "CanalNotificacion"},
            {"tipo": "asociacion", "de": "Notificador", "a": "CanalNotificacion", "texto": "usa"},
            {"tipo": "dependencia", "de": "NotificadorCorreo", "a": "CanalCorreo", "texto": "«crea»"},
            {"tipo": "dependencia", "de": "NotificadorSms", "a": "CanalSms", "texto": "«crea»"},
            {"tipo": "dependencia", "de": "NotificadorAplicacion", "a": "CanalAplicacion", "texto": "«crea»"},
            {"tipo": "dependencia", "de": "Notificador", "a": "SolicitudSoporte", "texto": "notifica"},
        ])

    # ---------------- 3. ABSTRACT FACTORY ----------------
    diagrama_clases(
        "03-abstract-factory-clases", "Patrón Abstract Factory: herramientas de soporte por sistema operativo", "#059669",
        [
            {"id": "FabricaHerramientasSoporte", "nombre": "FabricaHerramientasSoporte", "tipo": "interfaz",
             "metodos": ["+ crearDiagnostico() : Diagnostico", "+ crearAccesoRemoto() : AccesoRemoto",
                         "+ crearMantenimiento() : Mantenimiento"]},
            {"id": "FabricaWindows", "nombre": "FabricaWindows"},
            {"id": "FabricaLinux", "nombre": "FabricaLinux"},
            {"id": "TecnicoSoporte", "nombre": "TecnicoSoporte", "color": "#64748B",
             "atributos": ["- nombre : String"], "metodos": ["+ atenderEquipo(equipo : String) : List<String>"]},
            {"id": "Diagnostico", "nombre": "Diagnostico", "tipo": "interfaz", "color": "#475569",
             "metodos": ["+ obtenerSistema() : SistemaOperativo", "+ obtenerComando() : String", "+ ejecutar(equipo : String) : String"]},
            {"id": "AccesoRemoto", "nombre": "AccesoRemoto", "tipo": "interfaz", "color": "#475569",
             "metodos": ["+ obtenerSistema() : SistemaOperativo", "+ obtenerProtocolo() : String", "+ conectar(equipo : String) : String"]},
            {"id": "Mantenimiento", "nombre": "Mantenimiento", "tipo": "interfaz", "color": "#475569",
             "metodos": ["+ obtenerSistema() : SistemaOperativo", "+ obtenerPasos() : List<String>"]},
            {"id": "DiagnosticoWindows", "nombre": "DiagnosticoWindows", "color": "#2563EB"},
            {"id": "AccesoRemotoWindows", "nombre": "AccesoRemotoWindows", "color": "#2563EB"},
            {"id": "MantenimientoWindows", "nombre": "MantenimientoWindows", "color": "#2563EB"},
            {"id": "DiagnosticoLinux", "nombre": "DiagnosticoLinux", "color": "#B45309"},
            {"id": "AccesoRemotoLinux", "nombre": "AccesoRemotoLinux", "color": "#B45309"},
            {"id": "MantenimientoLinux", "nombre": "MantenimientoLinux", "color": "#B45309"},
        ],
        [
            {"tipo": "asociacion", "de": "TecnicoSoporte", "a": "FabricaHerramientasSoporte", "texto": "recibe"},
            {"tipo": "asociacion", "de": "TecnicoSoporte", "a": "Diagnostico"},
            {"tipo": "asociacion", "de": "TecnicoSoporte", "a": "AccesoRemoto"},
            {"tipo": "asociacion", "de": "TecnicoSoporte", "a": "Mantenimiento"},
            {"tipo": "realizacion", "de": "FabricaWindows", "a": "FabricaHerramientasSoporte"},
            {"tipo": "realizacion", "de": "FabricaLinux", "a": "FabricaHerramientasSoporte"},
            {"tipo": "realizacion", "de": "DiagnosticoWindows", "a": "Diagnostico"},
            {"tipo": "realizacion", "de": "DiagnosticoLinux", "a": "Diagnostico"},
            {"tipo": "realizacion", "de": "AccesoRemotoWindows", "a": "AccesoRemoto"},
            {"tipo": "realizacion", "de": "AccesoRemotoLinux", "a": "AccesoRemoto"},
            {"tipo": "realizacion", "de": "MantenimientoWindows", "a": "Mantenimiento"},
            {"tipo": "realizacion", "de": "MantenimientoLinux", "a": "Mantenimiento"},
            {"tipo": "dependencia", "de": "FabricaWindows", "a": "DiagnosticoWindows", "texto": "«crea»"},
            {"tipo": "dependencia", "de": "FabricaWindows", "a": "AccesoRemotoWindows"},
            {"tipo": "dependencia", "de": "FabricaWindows", "a": "MantenimientoWindows"},
            {"tipo": "dependencia", "de": "FabricaLinux", "a": "DiagnosticoLinux", "texto": "«crea»"},
            {"tipo": "dependencia", "de": "FabricaLinux", "a": "AccesoRemotoLinux"},
            {"tipo": "dependencia", "de": "FabricaLinux", "a": "MantenimientoLinux"},
        ], separacion=0.35,
        grupos=[("Familia Windows", "#2563EB", ["FabricaWindows", "DiagnosticoWindows", "AccesoRemotoWindows", "MantenimientoWindows"]),
                ("Familia Linux", "#B45309", ["FabricaLinux", "DiagnosticoLinux", "AccesoRemotoLinux", "MantenimientoLinux"])])

    # ---------------- 4. BUILDER ----------------
    diagrama_clases(
        "04-builder-clases", "Patrón Builder: construcción de solicitudes de soporte", "#EA580C",
        [
            {"id": "DirectorSolicitudes", "nombre": "DirectorSolicitudes",
             "atributos": ["- constructor : ConstructorSolicitud"],
             "metodos": ["+ construirFallaDeRedUrgente(solicitante, correo, laboratorio) : SolicitudSoporte",
                         "+ construirMantenimientoPreventivo(solicitante, correo, laboratorio, sistema) : SolicitudSoporte",
                         "+ construirEquipoNoEnciende(solicitante, celular, laboratorio, equipo) : SolicitudSoporte"]},
            {"id": "ConstructorSolicitud", "nombre": "ConstructorSolicitud",
             "atributos": ["- {static} consecutivo : AtomicInteger", "~ solicitante, contacto, laboratorio : String",
                           "~ equipo, descripcion : String", "~ tipo : TipoIncidencia", "~ prioridad : Prioridad = MEDIA",
                           "~ sistemaOperativo : SistemaOperativo = WINDOWS", "~ canalContacto : CanalContacto = CORREO",
                           "~ requiereVisita : boolean = false", "~ etiquetas : List<String>"],
             "metodos": ["+ solicitante(String) : ConstructorSolicitud", "+ contacto(String) : ConstructorSolicitud",
                         "+ laboratorio(String) : ConstructorSolicitud", "+ equipo(String) : ConstructorSolicitud",
                         "+ tipo(TipoIncidencia) : ConstructorSolicitud", "+ prioridad(Prioridad) : ConstructorSolicitud",
                         "+ descripcion(String) : ConstructorSolicitud", "+ agregarEtiqueta(String) : ConstructorSolicitud",
                         "+ reiniciar() : ConstructorSolicitud", "+ construir() : SolicitudSoporte",
                         "- validar() : List<String>", "- generarFolio() : String"]},
            {"id": "SolicitudSoporte", "nombre": "SolicitudSoporte", "color": "#475569",
             "atributos": ["- folio : String", "- solicitante : String", "- contacto : String", "- laboratorio : String",
                           "- tipo : TipoIncidencia", "- descripcion : String", "- equipo : String", "- prioridad : Prioridad",
                           "- sistemaOperativo : SistemaOperativo", "- canalContacto : CanalContacto",
                           "- requiereVisita : boolean", "- etiquetas : List<String>",
                           "- fechaCreacion : LocalDateTime", "- estado : EstadoSolicitud"],
             "metodos": ["~ SolicitudSoporte(constructor, folio)", "+ cambiarEstado(nuevoEstado : EstadoSolicitud)",
                         "+ getFolio() : String", "+ getPrioridad() : Prioridad", "..."]},
            {"id": "Prioridad", "nombre": "Prioridad", "tipo": "enum", "color": "#94A3B8",
             "atributos": ["BAJA", "MEDIA", "ALTA", "CRITICA"]},
            {"id": "TipoIncidencia", "nombre": "TipoIncidencia", "tipo": "enum", "color": "#94A3B8",
             "atributos": ["HARDWARE", "SOFTWARE", "RED", "PERIFERICO", "MANTENIMIENTO_PREVENTIVO"]},
            {"id": "EstadoSolicitud", "nombre": "EstadoSolicitud", "tipo": "enum", "color": "#94A3B8",
             "atributos": ["ABIERTA", "ASIGNADA", "EN_PROCESO", "RESUELTA", "CERRADA"]},
        ],
        [
            {"tipo": "agregacion", "de": "DirectorSolicitudes", "a": "ConstructorSolicitud", "texto": "dirige"},
            {"tipo": "dependencia", "de": "ConstructorSolicitud", "a": "SolicitudSoporte", "texto": "«crea»"},
            {"tipo": "dependencia", "de": "DirectorSolicitudes", "a": "SolicitudSoporte", "texto": "entrega"},
            {"tipo": "asociacion", "de": "SolicitudSoporte", "a": "EstadoSolicitud"},
            {"tipo": "asociacion", "de": "SolicitudSoporte", "a": "Prioridad"},
            {"tipo": "asociacion", "de": "SolicitudSoporte", "a": "TipoIncidencia"},
        ], separacion=0.5)

    # ---------------- 5. PROTOTYPE ----------------
    diagrama_clases(
        "05-prototype-clases", "Patrón Prototype: listas de mantenimiento clonadas", "#DB2777",
        [
            {"id": "Prototipo", "nombre": "Prototipo<T>", "tipo": "interfaz",
             "metodos": ["+ clonar() : T"]},
            {"id": "ChecklistMantenimiento", "nombre": "ChecklistMantenimiento",
             "atributos": ["- nombre : String", "- laboratorio : String", "- responsable : String",
                           "- tareas : List<TareaMantenimiento>"],
             "metodos": ["+ agregarTarea(tarea : TareaMantenimiento)", "+ obtenerTareas() : List<TareaMantenimiento>",
                         "+ totalMinutosEstimados() : int", "+ porcentajeAvance() : int",
                         "+ clonar() : ChecklistMantenimiento   «copia profunda»",
                         "+ clonarSuperficial() : ChecklistMantenimiento   «solo didáctico»"]},
            {"id": "TareaMantenimiento", "nombre": "TareaMantenimiento",
             "atributos": ["- descripcion : String", "- minutosEstimados : int", "- completada : boolean"],
             "metodos": ["+ marcarCompletada()", "+ clonar() : TareaMantenimiento"]},
            {"id": "RegistroPlantillas", "nombre": "RegistroPlantillas", "color": "#64748B",
             "atributos": ["- plantillas : Map<String, ChecklistMantenimiento>"],
             "metodos": ["+ registrar(clave : String, plantilla : ChecklistMantenimiento)",
                         "+ crear(clave : String) : ChecklistMantenimiento", "+ obtenerClaves() : List<String>"]},
        ],
        [
            {"tipo": "realizacion", "de": "ChecklistMantenimiento", "a": "Prototipo"},
            {"tipo": "realizacion", "de": "TareaMantenimiento", "a": "Prototipo"},
            {"tipo": "composicion", "de": "ChecklistMantenimiento", "a": "TareaMantenimiento", "mult_a": "0..*", "texto": "tareas"},
            {"tipo": "agregacion", "de": "RegistroPlantillas", "a": "ChecklistMantenimiento", "mult_a": "*", "texto": "plantillas"},
        ])


# ----------------------------------------------------------------------------
# Diagrama de paquetes
# ----------------------------------------------------------------------------
def generar_paquetes():
    """Diagrama de paquetes: cómo se organiza el código y qué depende de qué."""
    puml = """@startuml
title Arquitectura del proyecto: paquetes y dependencias
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
package "mx.edu.soporte" {
  [Principal] as Principal
  package "casosdeuso" as casosdeuso
  package "modelo" as modelo
  package "patrones" {
    package "singleton" as singleton
    package "factorymethod" as factorymethod
    package "abstractfactory" as abstractfactory
    package "builder" as builder
    package "prototype" as prototype
  }
}
package "pruebas (src/test)" as pruebas
Principal ..> casosdeuso
casosdeuso ..> singleton
casosdeuso ..> factorymethod
casosdeuso ..> abstractfactory
casosdeuso ..> builder
casosdeuso ..> prototype
factorymethod ..> builder
factorymethod ..> singleton
builder ..> singleton
builder ..> modelo
singleton ..> modelo
abstractfactory ..> modelo
pruebas ..> casosdeuso
pruebas ..> singleton
pruebas ..> factorymethod
pruebas ..> abstractfactory
pruebas ..> builder
pruebas ..> prototype
@enduml
"""
    dot = f'''digraph G {{
  rankdir=TB; labelloc=t; fontsize=18; fontname="{FUENTE}";
  label="Arquitectura del proyecto: paquetes y dependencias";
  nodesep=0.5; ranksep=0.9; pad=0.4; bgcolor="white";
  node [shape=folder, style=filled, fontname="{FUENTE}", fontsize=12, color="#334155", margin="0.25,0.15"];
  edge [arrowhead=vee, style=dashed, color="#475569"];
  Principal [shape=box, style="rounded,filled", fillcolor="#0F172A", fontcolor=white, label="Principal\\n(punto de entrada)"];
  casosdeuso [fillcolor="#E2E8F0", label="casosdeuso\\n6 casos de uso"];
  singleton [fillcolor="#DDD6FE", label="patrones.singleton"];
  factorymethod [fillcolor="#BFDBFE", label="patrones.factorymethod"];
  abstractfactory [fillcolor="#A7F3D0", label="patrones.abstractfactory"];
  builder [fillcolor="#FED7AA", label="patrones.builder"];
  prototype [fillcolor="#FBCFE8", label="patrones.prototype"];
  modelo [fillcolor="#F1F5F9", label="modelo\\n(enumeraciones)"];
  pruebas [fillcolor="#FEF9C3", label="pruebas (src/test)\\n40 pruebas automáticas"];
  Principal -> casosdeuso;
  casosdeuso -> singleton; casosdeuso -> factorymethod; casosdeuso -> abstractfactory;
  casosdeuso -> builder; casosdeuso -> prototype;
  factorymethod -> builder; factorymethod -> singleton;
  builder -> singleton; builder -> modelo;
  singleton -> modelo; abstractfactory -> modelo;
  pruebas -> casosdeuso [constraint=false];
  {{ rank=same; pruebas; Principal }}
}}
'''
    guardar("06-paquetes-arquitectura", puml, dot)


# ----------------------------------------------------------------------------
# Diagrama de casos de uso
# ----------------------------------------------------------------------------
def generar_casos_de_uso():
    """Diagrama de casos de uso: quién hace qué en el sistema y con qué patrón."""
    puml = """@startuml
title Casos de uso del sistema de soporte técnico
left to right direction
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
actor "Solicitante" as Solicitante
actor "Técnico de soporte" as Tecnico
actor "Jefatura de laboratorios" as Jefatura
rectangle "Sistema de gestión de soporte técnico" {
  usecase "Registrar solicitud\\n(Builder)" as UC1
  usecase "Validar datos de la solicitud\\n(Builder)" as UC1a
  usecase "Actualizar estado de la solicitud" as UC2
  usecase "Recibir aviso por su canal preferido\\n(Factory Method)" as UC3
  usecase "Atender equipo con herramientas\\ndel sistema operativo (Abstract Factory)" as UC4
  usecase "Generar lista de mantenimiento\\n(Prototype)" as UC5
  usecase "Consultar y ajustar configuración\\n(Singleton)" as UC6
  usecase "Consultar bitácora de eventos\\n(Singleton)" as UC7
}
Solicitante --> UC1
Jefatura --> UC1
Solicitante --> UC3
Tecnico --> UC2
Tecnico --> UC4
Tecnico --> UC5
Jefatura --> UC5
Jefatura --> UC6
Jefatura --> UC7
UC1 .> UC1a : <<include>>
UC2 .> UC3 : <<include>>
@enduml
"""
    dot = f'''digraph G {{
  rankdir=LR; labelloc=t; fontsize=18; fontname="{FUENTE}";
  label="Casos de uso del sistema de soporte técnico";
  nodesep=0.45; ranksep=1.6; pad=0.4; bgcolor="white";
  node [fontname="{FUENTE}", fontsize=11];
  edge [color="#334155", arrowhead=none];
  node [shape=box, style="rounded,filled", fillcolor="#0F172A", fontcolor=white, margin="0.25,0.18"];
  Solicitante [label="«actor»\\nSolicitante"];
  Tecnico [label="«actor»\\nTécnico de soporte"];
  Jefatura [label="«actor»\\nJefatura de laboratorios"];
  subgraph cluster_sistema {{
    label="Sistema de gestión de soporte técnico"; fontsize=13; style="rounded"; color="#94A3B8";
    node [shape=ellipse, style=filled, fontcolor="#0F172A", margin="0.2,0.12"];
    UC1 [fillcolor="#FED7AA", label="Registrar solicitud\\n(Builder)"];
    UC1a [fillcolor="#FED7AA", label="Validar datos de la solicitud\\n(Builder)"];
    UC2 [fillcolor="#E2E8F0", label="Actualizar estado\\nde la solicitud"];
    UC3 [fillcolor="#BFDBFE", label="Recibir aviso por su canal\\npreferido (Factory Method)"];
    UC4 [fillcolor="#A7F3D0", label="Atender equipo con herramientas\\ndel sistema operativo (Abstract Factory)"];
    UC5 [fillcolor="#FBCFE8", label="Generar lista de mantenimiento\\n(Prototype)"];
    UC6 [fillcolor="#DDD6FE", label="Consultar y ajustar configuración\\n(Singleton)"];
    UC7 [fillcolor="#DDD6FE", label="Consultar bitácora de eventos\\n(Singleton)"];
  }}
  Solicitante -> UC1; Jefatura -> UC1; Solicitante -> UC3;
  Tecnico -> UC2; Tecnico -> UC4; Tecnico -> UC5;
  Jefatura -> UC5; Jefatura -> UC6; Jefatura -> UC7;
  UC1 -> UC1a [style=dashed, arrowhead=vee, label="«include»", fontsize=10];
  UC2 -> UC3 [style=dashed, arrowhead=vee, label="«include»", fontsize=10];
}}
'''
    guardar("07-casos-de-uso", puml, dot)


# ----------------------------------------------------------------------------
# Diagrama de secuencia (matplotlib)
# ----------------------------------------------------------------------------
PARTICIPANTES = [
    ("C", "CasoUsoIntegrado"), ("CFG", "ConfiguracionSistema"), ("BIT", "BitacoraEventos"),
    ("DIR", "DirectorSolicitudes"), ("CON", "ConstructorSolicitud"), ("FAB", "FabricaLinux"),
    ("TEC", "TecnicoSoporte"), ("REG", "RegistroPlantillas"), ("NOT", "NotificadorCorreo"),
    ("CAN", "CanalCorreo"),
]

# (origen, destino, texto, tipo)  tipo: sync | ret | self
MENSAJES = [
    ("C", "CFG", "obtenerInstancia()", "sync"),
    ("CFG", "C", "instancia única", "ret"),
    ("C", "BIT", "obtenerInstancia() / limpiar()", "sync"),
    ("C", "DIR", "construirMantenimientoPreventivo(...)", "sync"),
    ("DIR", "CON", "reiniciar() ... construir()", "sync"),
    ("CON", "CFG", "getPrefijoFolio()", "sync"),
    ("CON", "BIT", "registrar(\"Constructor\", \"Solicitud creada\")", "sync"),
    ("DIR", "C", "SolicitudSoporte", "ret"),
    ("C", "FAB", "«crea» elegirFabrica(LINUX)", "sync"),
    ("C", "TEC", "«crea» TecnicoSoporte(nombre, fabrica)", "sync"),
    ("TEC", "FAB", "crearDiagnostico() / crearAccesoRemoto() / crearMantenimiento()", "sync"),
    ("C", "TEC", "atenderEquipo(\"LNX-001\")", "sync"),
    ("C", "REG", "crear(\"preventivo-mensual\")", "sync"),
    ("REG", "REG", "plantilla.clonar()", "self"),
    ("C", "NOT", "notificarCambioEstado(solicitud)", "sync"),
    ("NOT", "NOT", "crearCanal()  «método fábrica»", "self"),
    ("NOT", "CAN", "«crea» new CanalCorreo()", "sync"),
    ("NOT", "CAN", "enviar(destinatario, asunto, mensaje)", "sync"),
    ("NOT", "BIT", "registrar(\"Notificador\", \"Aviso enviado\")", "sync"),
]


def generar_secuencia():
    """Dibuja el diagrama de secuencia del caso de uso integrado y su fuente PlantUML."""
    # --- Fuente PlantUML ---
    puml = "@startuml\ntitle Secuencia del caso de uso integrado (los 5 patrones)\nskinparam shadowing false\n"
    puml += "skinparam defaultFontName DejaVu Sans\nautonumber\n"
    for pid, etiqueta in PARTICIPANTES:
        puml += f'participant "{etiqueta}" as {pid}\n'
    for origen, destino, texto, tipo in MENSAJES:
        flecha = "-->" if tipo == "ret" else "->"
        puml += f"{origen} {flecha} {destino} : {texto}\n"
    puml += "@enduml\n"

    # --- Imagen con matplotlib ---
    n = len(PARTICIPANTES)
    paso_x = 2.35
    paso_y = 0.62
    ancho = n * paso_x + 1.2
    alto = len(MENSAJES) * paso_y + 3.8
    fig, ax = plt.subplots(figsize=(ancho, alto))
    ax.set_xlim(0, ancho)
    ax.set_ylim(0, alto)
    ax.axis("off")
    ax.set_title("Secuencia del caso de uso integrado (los 5 patrones)", fontsize=16, fontname=FUENTE, pad=14)

    posiciones = {pid: 1.15 + i * paso_x for i, (pid, _) in enumerate(PARTICIPANTES)}
    colores = {"C": "#0F172A", "CFG": "#7C3AED", "BIT": "#7C3AED", "DIR": "#EA580C", "CON": "#EA580C",
               "FAB": "#059669", "TEC": "#059669", "REG": "#DB2777", "NOT": "#2563EB", "CAN": "#2563EB"}
    y_cabecera = alto - 1.2
    y_fin = 0.5

    for pid, etiqueta in PARTICIPANTES:
        x = posiciones[pid]
        ax.add_patch(FancyBboxPatch((x - 1.0, y_cabecera), 2.0, 0.6, boxstyle="round,pad=0.02,rounding_size=0.1",
                                    fc=colores[pid], ec="none"))
        ax.text(x, y_cabecera + 0.3, etiqueta, ha="center", va="center", color="white",
                fontsize=8.5, fontweight="bold", fontname=FUENTE)
        ax.plot([x, x], [y_cabecera, y_fin], color="#94A3B8", lw=1.2, ls=(0, (5, 4)), zorder=0)

    y = y_cabecera - 0.7
    for numero, (origen, destino, texto, tipo) in enumerate(MENSAJES, start=1):
        x1, x2 = posiciones[origen], posiciones[destino]
        etiqueta = f"{numero}. {texto}"
        if tipo == "self":
            # Mensaje a sí mismo: pequeño bucle a la derecha de la línea de vida
            ax.plot([x1, x1 + 0.5, x1 + 0.5, x1 + 0.04], [y, y, y - 0.28, y - 0.28], color="#0F172A", lw=1.4)
            ax.annotate("", xy=(x1 + 0.02, y - 0.28), xytext=(x1 + 0.3, y - 0.28),
                        arrowprops=dict(arrowstyle="-|>", color="#0F172A", lw=1.4))
            ax.text(x1 + 0.6, y - 0.14, etiqueta, ha="left", va="center", fontsize=8.5, fontname=FUENTE)
        else:
            estilo = "--" if tipo == "ret" else "-"
            ax.annotate("", xy=(x2, y), xytext=(x1, y),
                        arrowprops=dict(arrowstyle="->" if tipo == "ret" else "-|>", color="#0F172A", lw=1.4, ls=estilo))
            ax.text((x1 + x2) / 2, y + 0.1, etiqueta, ha="center", va="bottom", fontsize=8.5, fontname=FUENTE,
                    bbox=dict(fc="white", ec="none", pad=0.6))
        y -= paso_y + (0.3 if tipo == "self" else 0)  # los mensajes a sí mismo ocupan más alto

    fig.savefig(os.path.join(CARPETA, "08-secuencia-caso-integrado.png"), dpi=130, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    guardar("08-secuencia-caso-integrado", puml)


# ----------------------------------------------------------------------------
# Diagrama de actividades del flujo agéntico
# ----------------------------------------------------------------------------
def generar_flujo_agentico():
    """Diagrama de actividades del flujo agéntico con compuertas de calidad."""
    puml = """@startuml
title Flujo agéntico: de la especificación a la entrega
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
start
:Especificación (flujo-agentico/00-especificacion.md);
:Agente Planificador\\nDiseña clases, patrones y casos de uso;
repeat
  :Agente Programador\\nEscribe o corrige el código Java;
  :Compuerta 1: compilar (scripts/compilar.sh);
  :Agente Probador\\nEjecuta las pruebas (scripts/probar.sh);
repeat while (¿compila y pasan todas las pruebas?) is (no) not (sí)
:Compuerta 2: ejecutar casos de uso (scripts/ejecutar.sh);
:Agente Documentador\\nGenera UML, infografías y documentación .md;
:Agente Revisor\\nVerifica comentarios, español y estructura;
:Entrega: repositorio Git con el proyecto;
stop
@enduml
"""
    dot = f'''digraph G {{
  rankdir=TB; labelloc=t; fontsize=18; fontname="{FUENTE}";
  label="Flujo agéntico: de la especificación a la entrega";
  nodesep=0.5; ranksep=0.55; pad=0.4; bgcolor="white";
  node [shape=box, style="rounded,filled", fontname="{FUENTE}", fontsize=12, color="#334155", margin="0.3,0.16"];
  edge [color="#334155", arrowhead=vee, fontname="{FUENTE}", fontsize=11];
  inicio [shape=circle, label="", width=0.3, fillcolor="#0F172A"];
  espec [fillcolor="#E2E8F0", label="Especificación\\nflujo-agentico/00-especificacion.md"];
  plan [fillcolor="#DDD6FE", label="Agente Planificador\\nDiseña clases, patrones y casos de uso"];
  prog [fillcolor="#BFDBFE", label="Agente Programador\\nEscribe o corrige el código Java"];
  comp [fillcolor="#FEF9C3", label="Compuerta 1: compilar\\nscripts/compilar.sh"];
  prueba [fillcolor="#A7F3D0", label="Agente Probador\\nscripts/probar.sh (40 pruebas)"];
  decide [shape=diamond, style=filled, fillcolor="#FED7AA", label="¿Compila y pasan\\ntodas las pruebas?", margin="0.1,0.05"];
  ejec [fillcolor="#FEF9C3", label="Compuerta 2: ejecutar casos de uso\\nscripts/ejecutar.sh"];
  doc [fillcolor="#FBCFE8", label="Agente Documentador\\nUML, infografías y documentación .md"];
  rev [fillcolor="#E2E8F0", label="Agente Revisor\\nComentarios, español y estructura"];
  entrega [fillcolor="#0F172A", fontcolor=white, label="Entrega\\nRepositorio Git con el proyecto"];
  fin [shape=doublecircle, label="", width=0.25, fillcolor="#0F172A"];
  inicio -> espec -> plan -> prog -> comp -> prueba -> decide;
  decide -> prog [label="  no: corregir", constraint=false, color="#DC2626", fontcolor="#DC2626"];
  decide -> ejec [label="  sí"];
  ejec -> doc -> rev -> entrega -> fin;
}}
'''
    guardar("09-flujo-agentico-actividades", puml, dot)


# ----------------------------------------------------------------------------
# Programa principal
# ----------------------------------------------------------------------------
if __name__ == "__main__":
    os.makedirs(CARPETA, exist_ok=True)
    generar_clases()
    generar_paquetes()
    generar_casos_de_uso()
    generar_secuencia()
    generar_flujo_agentico()
    print("Diagramas UML listos en", os.path.relpath(CARPETA, RAIZ))

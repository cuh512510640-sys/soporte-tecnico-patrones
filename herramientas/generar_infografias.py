#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Generador de infografías de los 5 patrones de diseño creacionales.

Produce, dentro de docs/infografias/:
  - una infografía por patrón (definición conceptual, problema, solución, estructura,
    cuándo usarlo, ventajas, desventajas y su caso de uso en este proyecto);
  - una infografía resumen que compara los cinco patrones.

Uso:   python3 herramientas/generar_infografias.py
Requiere: Pillow (pip install pillow)
"""

import os
from PIL import Image, ImageDraw, ImageFont

# ----------------------------------------------------------------------------
# Configuración general
# ----------------------------------------------------------------------------
RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CARPETA_SALIDA = os.path.join(RAIZ, "docs", "infografias")

ANCHO = 1400          # ancho de cada infografía en píxeles
MARGEN = 60           # margen lateral
ESCALA = 1            # (se deja en 1; subir a 2 para imágenes más nítidas)

# Paleta de colores
COLOR_FONDO = "#F8FAFC"
COLOR_TEXTO = "#0F172A"
COLOR_SUAVE = "#475569"
COLOR_TARJETA = "#FFFFFF"
COLOR_BORDE = "#E2E8F0"

# ----------------------------------------------------------------------------
# Contenido de cada patrón
# ----------------------------------------------------------------------------
PATRONES = [
    {
        "archivo": "01-singleton.png",
        "nombre": "Singleton",
        "alias": "Instancia única",
        "subtitulo": "Una sola instancia con acceso global controlado",
        "color": "#7C3AED",
        "clave": "Única instancia",
        "pregunta": "¿Debe existir un solo objeto compartido?",
        "definicion": "Garantiza que una clase tenga una única instancia y proporciona "
                      "un punto de acceso global a ella.",
        "problema": "Algunos objetos, como la configuración o la bitácora, deben existir una sola vez. "
                    "Si cada módulo crea el suyo, aparecen datos contradictorios y registros dispersos.",
        "solucion": "La clase oculta su constructor (privado) y ofrece un método estático que crea la "
                    "instancia la primera vez y la reutiliza en las siguientes llamadas.",
        "usalo": ["Debe existir exactamente una instancia de la clase",
                  "Varios módulos comparten el mismo estado",
                  "El acceso debe ser controlado y seguro entre hilos"],
        "ventajas": ["Garantiza una única instancia",
                     "Punto de acceso global y controlado",
                     "Creación perezosa: solo cuando se usa"],
        "desventajas": ["Puede ocultar dependencias (estado global)",
                        "Exige cuidado con los hilos",
                        "Dificulta las pruebas si se abusa de él"],
        "proyecto": "ConfiguracionSistema (parámetros y tiempos límite) y BitacoraEventos "
                    "(registro único de eventos).",
    },
    {
        "archivo": "02-factory-method.png",
        "nombre": "Factory Method",
        "alias": "Método fábrica",
        "subtitulo": "Las subclases deciden qué objeto crear",
        "color": "#2563EB",
        "clave": "Subclase decide",
        "pregunta": "¿Qué objeto concreto debo crear?",
        "definicion": "Define una interfaz para crear un objeto, pero deja que las subclases "
                      "decidan qué clase concreta instanciar.",
        "problema": "El sistema debe avisar al solicitante por correo, SMS o aplicación, y mañana podría "
                    "sumarse otro canal. Llenar el código de condicionales hace costosa cada ampliación.",
        "solucion": "Una clase base define el algoritmo de notificación y delega en sus subclases un "
                    "método fábrica que devuelve el canal adecuado.",
        "usalo": ["No se conoce de antemano la clase exacta del objeto",
                  "Se quiere que las subclases elijan el producto",
                  "Deben poder agregarse variantes sin tocar el código existente"],
        "ventajas": ["Bajo acoplamiento con las clases concretas",
                     "Cumple el principio abierto/cerrado",
                     "Un solo lugar donde se crea cada producto"],
        "desventajas": ["Más clases: una subclase por variante",
                        "Jerarquías paralelas de creadores y productos"],
        "proyecto": "Notificador y sus subclases fabrican CanalCorreo, CanalSms o CanalAplicacion "
                    "para avisar el cambio de estado de una solicitud.",
    },
    {
        "archivo": "03-abstract-factory.png",
        "nombre": "Abstract Factory",
        "alias": "Fábrica abstracta",
        "subtitulo": "Familias completas de objetos relacionados",
        "color": "#059669",
        "clave": "Familia coherente",
        "pregunta": "¿Qué juego de objetos debe usarse junto?",
        "definicion": "Proporciona una interfaz para crear familias de objetos relacionados o "
                      "dependientes sin especificar sus clases concretas.",
        "problema": "Un técnico necesita diagnóstico, acceso remoto y mantenimiento del mismo sistema "
                    "operativo. Mezclar herramientas de Windows con las de Linux produce errores.",
        "solucion": "Una fábrica abstracta declara un método por cada producto; cada fábrica concreta "
                    "crea una familia completa y coherente (Windows o Linux).",
        "usalo": ["Hay varias familias de productos que deben usarse juntas",
                  "El cliente no debe depender de las clases concretas",
                  "Se debe garantizar la compatibilidad entre productos"],
        "ventajas": ["Garantiza productos compatibles entre sí",
                     "Aísla las clases concretas del cliente",
                     "Cambiar de familia es cambiar de fábrica"],
        "desventajas": ["Muchas interfaces y clases",
                        "Agregar un producto nuevo obliga a modificar todas las fábricas"],
        "proyecto": "FabricaWindows y FabricaLinux crean Diagnostico, AccesoRemoto y Mantenimiento "
                    "para el TecnicoSoporte.",
    },
    {
        "archivo": "04-builder.png",
        "nombre": "Builder",
        "alias": "Constructor",
        "subtitulo": "Construir objetos complejos paso a paso",
        "color": "#EA580C",
        "clave": "Paso a paso",
        "pregunta": "¿Cómo armo un objeto con muchas piezas?",
        "definicion": "Separa la construcción de un objeto complejo de su representación, de modo "
                      "que el mismo proceso de construcción pueda crear distintas representaciones.",
        "problema": "Una solicitud tiene más de diez datos y varios son opcionales. Un constructor con "
                    "tantos parámetros es ilegible y permite crear objetos incompletos o inválidos.",
        "solucion": "El constructor arma el objeto con pasos encadenados y valida las reglas al final; "
                    "el director guarda las recetas de construcción más frecuentes.",
        "usalo": ["El objeto tiene muchos parámetros, algunos opcionales",
                  "Hay que validar reglas antes de entregar el objeto",
                  "Se repiten secuencias de construcción conocidas"],
        "ventajas": ["Código legible gracias a la interfaz fluida",
                     "Valida antes de crear el objeto",
                     "Reutiliza recetas mediante el Director"],
        "desventajas": ["Agrega clases (constructor y director)",
                        "Más código que un constructor simple"],
        "proyecto": "ConstructorSolicitud arma SolicitudSoporte y DirectorSolicitudes ofrece "
                    "tres recetas (falla de red, preventivo, equipo que no enciende).",
    },
    {
        "archivo": "05-prototype.png",
        "nombre": "Prototype",
        "alias": "Prototipo",
        "subtitulo": "Crear objetos copiando uno existente",
        "color": "#DB2777",
        "clave": "Clonar",
        "pregunta": "¿Puedo copiar uno que ya existe?",
        "definicion": "Especifica los tipos de objetos a crear mediante una instancia prototípica y "
                      "crea nuevos objetos copiando ese prototipo.",
        "problema": "Cada mes se necesita la misma lista de mantenimiento para muchos laboratorios. "
                    "Armarla desde cero cada vez es repetitivo y se olvidan tareas.",
        "solucion": "Se prepara una plantilla y se clona (copia profunda) para cada laboratorio; "
                    "solo se cambian los datos propios de cada copia.",
        "usalo": ["Crear el objeto desde cero es costoso o repetitivo",
                  "Se necesitan muchas copias casi idénticas",
                  "Se quiere evitar jerarquías de fábricas"],
        "ventajas": ["Evita repetir la configuración inicial",
                     "Clona sin depender de la clase concreta",
                     "Permite registrar plantillas en ejecución"],
        "desventajas": ["Clonar objetos con referencias circulares es difícil",
                        "Hay que decidir entre copia superficial y profunda"],
        "proyecto": "ChecklistMantenimiento se clona desde RegistroPlantillas con clonar() "
                    "profundo para cada laboratorio.",
    },
]


# ----------------------------------------------------------------------------
# Utilidades de dibujo
# ----------------------------------------------------------------------------
def buscar_fuente(peso, tamano):
    """Busca una fuente disponible en el sistema (Inter, Arial, Liberation o DejaVu)."""
    candidatas = [
        f"/usr/share/fonts/opentype/inter/Inter-{peso}.otf",
        f"C:/Windows/Fonts/segoeui{'b' if peso == 'Bold' else ''}.ttf",
        f"C:/Windows/Fonts/arial{'bd' if peso == 'Bold' else ''}.ttf",
        f"/usr/share/fonts/truetype/liberation/LiberationSans-{'Bold' if peso in ('Bold', 'SemiBold') else 'Regular'}.ttf",
        f"/usr/share/fonts/truetype/dejavu/DejaVuSans{'-Bold' if peso in ('Bold', 'SemiBold') else ''}.ttf",
        f"/System/Library/Fonts/Supplemental/Arial{' Bold' if peso == 'Bold' else ''}.ttf",
    ]
    for ruta in candidatas:
        if os.path.exists(ruta):
            return ImageFont.truetype(ruta, tamano * ESCALA)
    return ImageFont.load_default()


def envolver(dibujo, texto, fuente, ancho_max):
    """Divide un texto en renglones que quepan en 'ancho_max' píxeles."""
    palabras = texto.split()
    renglones, actual = [], ""
    for palabra in palabras:
        prueba = (actual + " " + palabra).strip()
        if dibujo.textlength(prueba, font=fuente) <= ancho_max:
            actual = prueba
        else:
            renglones.append(actual)
            actual = palabra
    if actual:
        renglones.append(actual)
    return renglones


def alto_texto(dibujo, texto, fuente, ancho_max, interlineado=1.45):
    """Calcula el alto que ocupará un párrafo."""
    renglones = envolver(dibujo, texto, fuente, ancho_max)
    return int(len(renglones) * fuente.size * interlineado)


def dibujar_parrafo(dibujo, x, y, texto, fuente, ancho_max, color, interlineado=1.45):
    """Dibuja un párrafo y devuelve la coordenada Y donde termina."""
    for renglon in envolver(dibujo, texto, fuente, ancho_max):
        dibujo.text((x, y), renglon, font=fuente, fill=color)
        y += int(fuente.size * interlineado)
    return y


def alto_lista(dibujo, items, fuente, ancho_max):
    """Alto de una lista con viñetas."""
    total = 0
    for item in items:
        total += alto_texto(dibujo, item, fuente, ancho_max - 28) + 8
    return total


def dibujar_lista(dibujo, x, y, items, fuente, ancho_max, color_vineta, color_texto):
    """Dibuja una lista con viñetas circulares de color y devuelve la Y final."""
    for item in items:
        radio = 5 * ESCALA
        cy = y + int(fuente.size * 0.72)
        dibujo.ellipse((x, cy - radio, x + 2 * radio, cy + radio), fill=color_vineta)
        y = dibujar_parrafo(dibujo, x + 28, y, item, fuente, ancho_max - 28, color_texto) + 8
    return y


def tarjeta(dibujo, x, y, ancho, alto, color_borde=COLOR_BORDE, relleno=COLOR_TARJETA, radio=22):
    """Dibuja un rectángulo redondeado (tarjeta)."""
    dibujo.rounded_rectangle((x, y, x + ancho, y + alto), radius=radio, fill=relleno,
                             outline=color_borde, width=2)


def etiqueta_titulo(dibujo, x, y, texto, color, fuente):
    """Dibuja el título de una sección con una barrita de color a la izquierda."""
    dibujo.rounded_rectangle((x, y + 2, x + 8, y + fuente.size + 4), radius=4, fill=color)
    dibujo.text((x + 20, y), texto.upper(), font=fuente, fill=color)


# ----- Primitivas para los mini-diagramas de estructura -----
def caja(dibujo, x, y, ancho, alto, titulo, color, sub=None, relleno="#FFFFFF",
         fuente_titulo=None, fuente_sub=None, texto_color=None):
    """Caja tipo clase UML simplificada con título y subtítulo opcional."""
    dibujo.rounded_rectangle((x, y, x + ancho, y + alto), radius=10, fill=relleno,
                             outline=color, width=3)
    ft = fuente_titulo or buscar_fuente("SemiBold", 17)
    fs = fuente_sub or buscar_fuente("Regular", 14)
    tc = texto_color or COLOR_TEXTO
    if sub:
        ancho_t = dibujo.textlength(titulo, font=ft)
        dibujo.text((x + (ancho - ancho_t) / 2, y + 10), titulo, font=ft, fill=tc)
        dibujo.line((x + 3, y + 10 + ft.size + 10, x + ancho - 3, y + 10 + ft.size + 10), fill=color, width=2)
        yy = y + 10 + ft.size + 18
        for linea in sub:
            dibujo.text((x + 12, yy), linea, font=fs, fill=COLOR_SUAVE)
            yy += int(fs.size * 1.4)
    else:
        ancho_t = dibujo.textlength(titulo, font=ft)
        dibujo.text((x + (ancho - ancho_t) / 2, y + (alto - ft.size) / 2 - 2), titulo, font=ft, fill=tc)


def flecha(dibujo, p1, p2, color, discontinua=False, cabeza="abierta", grosor=3):
    """Dibuja una flecha de p1 a p2. cabeza: 'abierta' (->), 'hueca' (triángulo vacío) o 'ninguna'."""
    import math
    x1, y1 = p1
    x2, y2 = p2
    largo = math.hypot(x2 - x1, y2 - y1)
    if largo == 0:
        return
    ux, uy = (x2 - x1) / largo, (y2 - y1) / largo
    # Se acorta la línea para que no pise la cabeza
    fin = largo - (14 if cabeza != "ninguna" else 0)
    if discontinua:
        pos = 0.0
        while pos < fin:
            a = pos
            b = min(pos + 10, fin)
            dibujo.line((x1 + ux * a, y1 + uy * a, x1 + ux * b, y1 + uy * b), fill=color, width=grosor)
            pos += 18
    else:
        dibujo.line((x1, y1, x1 + ux * fin, y1 + uy * fin), fill=color, width=grosor)
    if cabeza == "ninguna":
        return
    # Cabeza triangular
    px, py = -uy, ux
    base = (x2 - ux * 16, y2 - uy * 16)
    izq = (base[0] + px * 8, base[1] + py * 8)
    der = (base[0] - px * 8, base[1] - py * 8)
    if cabeza == "hueca":
        dibujo.polygon([(x2, y2), izq, der], fill="#FFFFFF", outline=color)
        dibujo.line([(x2, y2), izq, der, (x2, y2)], fill=color, width=2)
    else:
        dibujo.line([izq, (x2, y2), der], fill=color, width=grosor)


def texto_centrado(dibujo, cx, y, texto, fuente, color):
    """Dibuja un texto centrado horizontalmente en cx."""
    ancho = dibujo.textlength(texto, font=fuente)
    dibujo.text((cx - ancho / 2, y), texto, font=fuente, fill=color)


# ----------------------------------------------------------------------------
# Íconos del encabezado (formas simples en blanco)
# ----------------------------------------------------------------------------
def icono(dibujo, nombre, cx, cy, color_fondo):
    """Dibuja un ícono representativo del patrón dentro del encabezado."""
    blanco = "#FFFFFF"
    translucido = "#FFFFFFAA"
    if nombre == "Singleton":           # un solo círculo grande con un "1"
        dibujo.ellipse((cx - 70, cy - 70, cx + 70, cy + 70), outline=blanco, width=8)
        f = buscar_fuente("Bold", 90)
        texto_centrado(dibujo, cx, cy - 60, "1", f, blanco)
    elif nombre == "Factory Method":    # una caja que produce tres figuras
        dibujo.rounded_rectangle((cx - 90, cy - 30, cx - 30, cy + 30), radius=10, outline=blanco, width=7)
        for i, dy in enumerate((-55, 0, 55)):
            flecha(dibujo, (cx - 24, cy), (cx + 20, cy + dy), blanco, grosor=5)
        dibujo.ellipse((cx + 28, cy - 78, cx + 76, cy - 30), outline=blanco, width=6)
        dibujo.rectangle((cx + 28, cy - 24, cx + 76, cy + 24), outline=blanco, width=6)
        dibujo.polygon([(cx + 28, cy + 78), (cx + 76, cy + 78), (cx + 52, cy + 34)], outline=blanco)
        dibujo.line([(cx + 28, cy + 78), (cx + 76, cy + 78), (cx + 52, cy + 34), (cx + 28, cy + 78)], fill=blanco, width=6)
    elif nombre == "Abstract Factory":  # cuadrícula 2 familias x 3 productos
        for fila in range(2):
            for col in range(3):
                x0 = cx - 85 + col * 60
                y0 = cy - 62 + fila * 70
                if fila == 0:
                    dibujo.rounded_rectangle((x0, y0, x0 + 48, y0 + 48), radius=8, outline=blanco, width=6)
                else:
                    dibujo.rounded_rectangle((x0, y0, x0 + 48, y0 + 48), radius=8, fill=blanco)
    elif nombre == "Builder":           # ladrillos apilados
        filas = [(-62, [(-85, -5), (0, 85)]), (-8, [(-45, 45)]), (46, [(-85, -5), (0, 85)])]
        for dy, bloques in filas:
            for a, b in bloques:
                dibujo.rounded_rectangle((cx + a, cy + dy, cx + b, cy + dy + 44), radius=6, fill=blanco)
    elif nombre == "Prototype":         # tres copias superpuestas
        for i in range(3):
            off = (2 - i) * 26
            relleno = blanco if i == 0 else color_fondo
            dibujo.rounded_rectangle((cx - 60 + off, cy - 70 + off, cx + 40 + off, cy + 30 + off), radius=14,
                                     fill=relleno, outline=blanco, width=6)


# ----------------------------------------------------------------------------
# Mini-diagramas de estructura (uno por patrón)
# ----------------------------------------------------------------------------
def estructura(dibujo, nombre, x, y, ancho, color):
    """Dibuja el diagrama de estructura del patrón en el área (x, y, ancho, 330)."""
    cx = x + ancho // 2
    f_chico = buscar_fuente("Regular", 14)
    f_med = buscar_fuente("SemiBold", 15)

    if nombre == "Singleton":
        # Tres módulos cliente apuntando a la única clase
        for i, texto in enumerate(["Módulo A", "Módulo B", "Módulo C"]):
            yy = y + 40 + i * 85
            caja(dibujo, x + 40, yy, 200, 52, texto, COLOR_SUAVE)
            flecha(dibujo, (x + 240, yy + 26), (cx - 150, y + 165), color, grosor=3)
        texto_centrado(dibujo, x + 330, y + 70, "obtenerInstancia()", f_chico, COLOR_SUAVE)
        caja(dibujo, cx - 150, y + 65, 400, 200, "ConfiguracionSistema", color,
             sub=["- instancia : ConfiguracionSistema  {static}",
                  "- ConfiguracionSistema()   ← constructor privado",
                  "",
                  "+ obtenerInstancia() : ConfiguracionSistema",
                  "+ obtenerHorasLimite(prioridad) : int"],
             fuente_sub=buscar_fuente("Regular", 14))
        # Nota explicativa
        dibujo.rounded_rectangle((x + ancho - 270, y + 65, x + ancho - 20, y + 265), radius=12,
                                 fill=color + "18", outline=color, width=2)
        yy = dibujar_parrafo(dibujo, x + ancho - 252, y + 82,
                             "Todos los módulos reciben SIEMPRE el mismo objeto.",
                             buscar_fuente("SemiBold", 16), 215, color)
        dibujar_parrafo(dibujo, x + ancho - 252, yy + 8,
                        "La clase controla su propia creación.", f_chico, 215, COLOR_SUAVE)

    elif nombre == "Factory Method":
        # Columna izquierda: creadores; derecha: productos
        izq = x + 30
        der = x + ancho - 380
        caja(dibujo, izq, y + 20, 340, 82, "«abstract» Notificador", color,
             sub=["# crearCanal() : CanalNotificacion", "   ↑ este es el MÉTODO FÁBRICA"],
             fuente_sub=buscar_fuente("Regular", 13))
        caja(dibujo, izq - 5, y + 215, 165, 50, "NotificadorCorreo", color, fuente_titulo=buscar_fuente("SemiBold", 15))
        caja(dibujo, izq + 180, y + 215, 165, 50, "NotificadorSms", color, fuente_titulo=buscar_fuente("SemiBold", 15))
        flecha(dibujo, (izq + 78, y + 215), (izq + 120, y + 102), color, cabeza="hueca", grosor=3)
        flecha(dibujo, (izq + 262, y + 215), (izq + 220, y + 102), color, cabeza="hueca", grosor=3)

        caja(dibujo, der, y + 20, 350, 78, "«interface» CanalNotificacion", COLOR_SUAVE,
             sub=["+ enviar(destinatario, asunto, mensaje)"], fuente_sub=buscar_fuente("Regular", 13))
        caja(dibujo, der, y + 215, 165, 50, "CanalCorreo", COLOR_SUAVE, fuente_titulo=buscar_fuente("SemiBold", 15))
        caja(dibujo, der + 185, y + 215, 165, 50, "CanalSms", COLOR_SUAVE, fuente_titulo=buscar_fuente("SemiBold", 15))
        flecha(dibujo, (der + 82, y + 215), (der + 120, y + 98), COLOR_SUAVE, discontinua=True, cabeza="hueca", grosor=3)
        flecha(dibujo, (der + 267, y + 215), (der + 230, y + 98), COLOR_SUAVE, discontinua=True, cabeza="hueca", grosor=3)

        # Flechas de creación entre filas
        flecha(dibujo, (izq + 345, y + 240), (der, y + 240), color, discontinua=True, grosor=3)
        texto_centrado(dibujo, (izq + 345 + der) // 2, y + 210, "«crea»", f_med, color)
        texto_centrado(dibujo, cx, y + 295, "Cada creador concreto decide qué producto fabrica",
                       buscar_fuente("Regular", 15), COLOR_SUAVE)

    elif nombre == "Abstract Factory":
        izq = x + 25
        caja(dibujo, izq, y + 15, 360, 108, "«interface» FabricaHerramientasSoporte", color,
             sub=["+ crearDiagnostico()", "+ crearAccesoRemoto()", "+ crearMantenimiento()"],
             fuente_titulo=buscar_fuente("SemiBold", 15), fuente_sub=buscar_fuente("Regular", 13))
        caja(dibujo, izq - 5, y + 215, 170, 52, "FabricaWindows", color, fuente_titulo=buscar_fuente("SemiBold", 15))
        caja(dibujo, izq + 195, y + 215, 170, 52, "FabricaLinux", color, fuente_titulo=buscar_fuente("SemiBold", 15))
        flecha(dibujo, (izq + 80, y + 215), (izq + 120, y + 123), color, cabeza="hueca", grosor=3)
        flecha(dibujo, (izq + 280, y + 215), (izq + 240, y + 123), color, cabeza="hueca", grosor=3)

        # Cuadrícula de productos: filas = familias, columnas = tipos de producto
        gx = x + 470
        columnas = ["Diagnóstico", "Acceso remoto", "Mantenimiento"]
        for j, nombre_col in enumerate(columnas):
            texto_centrado(dibujo, gx + 90 + j * 200 + 20, y + 15, nombre_col, f_med, COLOR_SUAVE)
        familias = [("Windows", y + 70, "#2563EB"), ("Linux", y + 175, "#475569")]
        productos = [["DiagnosticoWindows", "AccesoRemotoWindows", "MantenimientoWindows"],
                     ["DiagnosticoLinux", "AccesoRemotoLinux", "MantenimientoLinux"]]
        for i, (fam, yy, col_fam) in enumerate(familias):
            dibujo.rounded_rectangle((gx - 20, yy - 8, gx + 610 + 20, yy + 78), radius=14,
                                     fill=col_fam + "14", outline=col_fam, width=2)
            dibujo.text((gx - 8, yy - 36 + 6), "", font=f_chico, fill=col_fam)
            for j in range(3):
                caja(dibujo, gx + j * 200 + 5, yy + 8, 180, 56, productos[i][j], col_fam,
                     fuente_titulo=buscar_fuente("SemiBold", 13))
        flecha(dibujo, (izq + 360, y + 240), (gx - 22, y + 190), color, discontinua=True, grosor=3)
        flecha(dibujo, (izq + 360, y + 230), (gx - 22, y + 120), color, discontinua=True, grosor=3)
        texto_centrado(dibujo, gx + 305, y + 290, "Cada fábrica produce una FAMILIA completa y compatible",
                       buscar_fuente("Regular", 15), COLOR_SUAVE)

    elif nombre == "Builder":
        # Director -> Constructor -> Producto
        ancho_caja = 330
        sep = (ancho - 3 * ancho_caja) // 4
        xs = [x + sep + i * (ancho_caja + sep) for i in range(3)]
        yy = y + 20
        caja(dibujo, xs[0], yy, ancho_caja, 110, "DirectorSolicitudes", color,
             sub=["+ construirFallaDeRedUrgente()", "+ construirMantenimientoPreventivo()"],
             fuente_sub=buscar_fuente("Regular", 13))
        caja(dibujo, xs[1], yy, ancho_caja, 110, "ConstructorSolicitud", color,
             sub=["+ solicitante(...) : ConstructorSolicitud", "+ construir() : SolicitudSoporte"],
             fuente_sub=buscar_fuente("Regular", 13))
        caja(dibujo, xs[2], yy, ancho_caja, 110, "SolicitudSoporte", COLOR_SUAVE,
             sub=["- folio, solicitante, laboratorio...", "(producto validado e inmutable)"],
             fuente_sub=buscar_fuente("Regular", 13))
        flecha(dibujo, (xs[0] + ancho_caja, yy + 55), (xs[1], yy + 55), color, grosor=3)
        flecha(dibujo, (xs[1] + ancho_caja, yy + 55), (xs[2], yy + 55), color, grosor=3)
        texto_centrado(dibujo, xs[0] + ancho_caja + sep // 2, yy + 22, "dirige", f_chico, COLOR_SUAVE)
        texto_centrado(dibujo, xs[1] + ancho_caja + sep // 2, yy + 22, "crea", f_chico, COLOR_SUAVE)
        # Cadena de pasos fluida
        texto_centrado(dibujo, cx, y + 160, "Pasos encadenados (interfaz fluida) y validación final",
                       buscar_fuente("SemiBold", 16), color)
        pasos = ["solicitante()", "contacto()", "laboratorio()", "tipo()", "prioridad()", "descripcion()", "construir()"]
        total = sum(dibujo.textlength(p, font=f_chico) + 36 for p in pasos) + 14 * (len(pasos) - 1)
        px = cx - total / 2
        for i, paso in enumerate(pasos):
            w = dibujo.textlength(paso, font=f_chico) + 36
            es_final = i == len(pasos) - 1
            dibujo.rounded_rectangle((px, y + 200, px + w, y + 244), radius=22,
                                     fill=color if es_final else color + "22", outline=color, width=2)
            dibujo.text((px + 18, y + 211), paso, font=f_chico, fill="#FFFFFF" if es_final else COLOR_TEXTO)
            if i < len(pasos) - 1:
                flecha(dibujo, (px + w + 2, y + 222), (px + w + 14, y + 222), color, grosor=2)
            px += w + 14
        texto_centrado(dibujo, cx, y + 275,
                       "Si falta un dato obligatorio o se rompe una regla, construir() rechaza la solicitud",
                       buscar_fuente("Regular", 15), COLOR_SUAVE)

    elif nombre == "Prototype":
        caja(dibujo, x + 25, y + 15, 330, 78, "«interface» Prototipo<T>", color,
             sub=["+ clonar() : T"], fuente_sub=buscar_fuente("Regular", 14))
        caja(dibujo, x + 25, y + 180, 330, 110, "ChecklistMantenimiento", color,
             sub=["- laboratorio, responsable", "- tareas : List<TareaMantenimiento>", "+ clonar()   ← copia profunda"],
             fuente_sub=buscar_fuente("Regular", 13))
        flecha(dibujo, (x + 190, y + 180), (x + 190, y + 93), color, discontinua=True, cabeza="hueca", grosor=3)

        # Registro de plantillas -> copias
        caja(dibujo, x + 450, y + 85, 270, 100, "RegistroPlantillas", color,
             sub=["+ registrar(clave, plantilla)", "+ crear(clave) : copia"],
             fuente_sub=buscar_fuente("Regular", 13))
        flecha(dibujo, (x + 355, y + 235), (x + 450, y + 160), color, grosor=3)
        etiquetas = ["Laboratorio 1", "Laboratorio 2", "Laboratorio 3"]
        for i, texto in enumerate(etiquetas):
            yy = y + 20 + i * 92
            caja(dibujo, x + ancho - 330, yy, 300, 70, texto, color, relleno=color + "14",
                 sub=["copia independiente"], fuente_sub=buscar_fuente("Regular", 13))
            flecha(dibujo, (x + 720, y + 135), (x + ancho - 330, yy + 35), color, grosor=3)
        texto_centrado(dibujo, x + 585, y + 195, "cada petición ejecuta clonar()", f_chico, color)


# ----------------------------------------------------------------------------
# Infografía de un patrón
# ----------------------------------------------------------------------------
def generar_patron(datos):
    """Dibuja y guarda la infografía completa de un patrón."""
    lienzo = Image.new("RGB", (ANCHO, 3200), COLOR_FONDO)
    d = ImageDraw.Draw(lienzo, "RGBA")
    color = datos["color"]

    f_etiqueta = buscar_fuente("SemiBold", 18)
    f_titulo = buscar_fuente("Bold", 84)
    f_sub = buscar_fuente("Medium", 28)
    f_seccion = buscar_fuente("Bold", 17)
    f_def = buscar_fuente("Medium", 30)
    f_texto = buscar_fuente("Regular", 21)
    f_pie = buscar_fuente("Regular", 16)

    # ---- Encabezado de color ----
    alto_enc = 290
    d.rectangle((0, 0, ANCHO, alto_enc), fill=color)
    d.text((MARGEN, 50), "PATRÓN DE DISEÑO CREACIONAL", font=f_etiqueta, fill="#FFFFFFCC")
    d.text((MARGEN, 82), datos["nombre"], font=f_titulo, fill="#FFFFFF")
    d.text((MARGEN, 190), datos["subtitulo"], font=f_sub, fill="#FFFFFFEE")
    d.rounded_rectangle((MARGEN, 238, MARGEN + d.textlength(datos["alias"], font=f_etiqueta) + 36, 274),
                        radius=18, fill="#FFFFFF33")
    d.text((MARGEN + 18, 247), datos["alias"], font=f_etiqueta, fill="#FFFFFF")
    icono(d, datos["nombre"], ANCHO - MARGEN - 110, alto_enc // 2, color)

    y = alto_enc + 40
    ancho_util = ANCHO - 2 * MARGEN

    # ---- Definición conceptual (tarjeta destacada) ----
    h_def = alto_texto(d, datos["definicion"], f_def, ancho_util - 80, 1.4) + 100
    d.rounded_rectangle((MARGEN, y, MARGEN + ancho_util, y + h_def), radius=24, fill=color + "14",
                        outline=color, width=3)
    etiqueta_titulo(d, MARGEN + 36, y + 26, "Definición conceptual", color, f_seccion)
    dibujar_parrafo(d, MARGEN + 40, y + 62, datos["definicion"], f_def, ancho_util - 80, COLOR_TEXTO, 1.4)
    y += h_def + 30

    # ---- Problema y solución (dos columnas) ----
    col_ancho = (ancho_util - 30) // 2
    h_ps = max(alto_texto(d, datos["problema"], f_texto, col_ancho - 60),
               alto_texto(d, datos["solucion"], f_texto, col_ancho - 60)) + 90
    for i, (titulo, texto) in enumerate([("El problema", datos["problema"]), ("La solución", datos["solucion"])]):
        cx0 = MARGEN + i * (col_ancho + 30)
        tarjeta(d, cx0, y, col_ancho, h_ps)
        etiqueta_titulo(d, cx0 + 30, y + 26, titulo, color, f_seccion)
        dibujar_parrafo(d, cx0 + 30, y + 62, texto, f_texto, col_ancho - 60, COLOR_TEXTO)
    y += h_ps + 30

    # ---- Estructura (diagrama) ----
    h_est = 410
    tarjeta(d, MARGEN, y, ancho_util, h_est)
    etiqueta_titulo(d, MARGEN + 30, y + 24, "Estructura del patrón en este proyecto", color, f_seccion)
    estructura(d, datos["nombre"], MARGEN + 20, y + 64, ancho_util - 40, color)
    y += h_est + 30

    # ---- Tres columnas: cuándo, ventajas, desventajas ----
    col3 = (ancho_util - 2 * 24) // 3
    secciones = [("Úsalo cuando", datos["usalo"], color),
                 ("Ventajas", datos["ventajas"], "#16A34A"),
                 ("Desventajas", datos["desventajas"], "#DC2626")]
    h_3 = max(alto_lista(d, s[1], f_texto, col3 - 56) for s in secciones) + 90
    for i, (titulo, items, col) in enumerate(secciones):
        cx0 = MARGEN + i * (col3 + 24)
        tarjeta(d, cx0, y, col3, h_3)
        etiqueta_titulo(d, cx0 + 28, y + 26, titulo, col, f_seccion)
        dibujar_lista(d, cx0 + 28, y + 64, items, f_texto, col3 - 56, col, COLOR_TEXTO)
    y += h_3 + 30

    # ---- Banda: en este proyecto ----
    h_proy = alto_texto(d, datos["proyecto"], f_texto, ancho_util - 80 - 280) + 76
    h_proy = max(h_proy, 170)
    d.rounded_rectangle((MARGEN, y, MARGEN + ancho_util, y + h_proy), radius=24, fill=COLOR_TEXTO)
    d.text((MARGEN + 40, y + 28), "EN ESTE PROYECTO", font=f_seccion, fill=color if color != "#7C3AED" else "#C4B5FD")
    d.text((MARGEN + 40, y + 28), "EN ESTE PROYECTO", font=f_seccion, fill="#FFFFFF")
    dibujar_parrafo(d, MARGEN + 40, y + 62, datos["proyecto"], f_texto, ancho_util - 80 - 280, "#E2E8F0")
    # Palabra clave y pregunta guía a la derecha
    d.rounded_rectangle((MARGEN + ancho_util - 300, y + 20, MARGEN + ancho_util - 24, y + h_proy - 20),
                        radius=18, fill=color)
    texto_centrado(d, MARGEN + ancho_util - 162, y + h_proy // 2 - 42, "PALABRA CLAVE", buscar_fuente("SemiBold", 14), "#FFFFFFCC")
    texto_centrado(d, MARGEN + ancho_util - 162, y + h_proy // 2 - 20, datos["clave"], buscar_fuente("Bold", 26), "#FFFFFF")
    pregunta = envolver(d, datos["pregunta"], buscar_fuente("Medium", 15), 250)
    yy = y + h_proy // 2 + 16
    for renglon in pregunta:
        texto_centrado(d, MARGEN + ancho_util - 162, yy, renglon, buscar_fuente("Medium", 15), "#FFFFFFEE")
        yy += 21
    y += h_proy + 30

    # ---- Pie ----
    d.text((MARGEN, y), "Sistema de gestión de soporte técnico para laboratorios de informática · Patrones creacionales en Java",
           font=f_pie, fill=COLOR_SUAVE)
    d.text((MARGEN, y + 26), "Referencia conceptual: Gamma, Helm, Johnson y Vlissides (1994). Design Patterns: Elements of Reusable Object-Oriented Software.",
           font=f_pie, fill=COLOR_SUAVE)
    y += 80

    lienzo = lienzo.crop((0, 0, ANCHO, y))
    ruta = os.path.join(CARPETA_SALIDA, datos["archivo"])
    lienzo.save(ruta)
    print("Generada:", os.path.relpath(ruta, RAIZ))


# ----------------------------------------------------------------------------
# Infografía resumen
# ----------------------------------------------------------------------------
def generar_resumen():
    """Dibuja la infografía que compara los cinco patrones en una sola imagen."""
    lienzo = Image.new("RGB", (ANCHO, 3000), COLOR_FONDO)
    d = ImageDraw.Draw(lienzo, "RGBA")
    f_etiqueta = buscar_fuente("SemiBold", 18)
    f_titulo = buscar_fuente("Bold", 62)
    f_sub = buscar_fuente("Medium", 26)
    f_nombre = buscar_fuente("Bold", 29)
    f_texto = buscar_fuente("Regular", 20)
    f_chico = buscar_fuente("SemiBold", 15)
    f_pie = buscar_fuente("Regular", 16)

    # Encabezado
    alto_enc = 240
    d.rectangle((0, 0, ANCHO, alto_enc), fill=COLOR_TEXTO)
    d.text((MARGEN, 44), "RESUMEN VISUAL", font=f_etiqueta, fill="#94A3B8")
    d.text((MARGEN, 76), "Patrones de diseño creacionales", font=f_titulo, fill="#FFFFFF")
    d.text((MARGEN, 160), "Cómo se crean los objetos: cinco respuestas a cinco problemas distintos", font=f_sub, fill="#CBD5E1")
    # Franja de colores
    ancho_franja = ANCHO // len(PATRONES)
    for i, p in enumerate(PATRONES):
        d.rectangle((i * ancho_franja, alto_enc - 10, (i + 1) * ancho_franja, alto_enc), fill=p["color"])

    y = alto_enc + 40
    ancho_util = ANCHO - 2 * MARGEN
    ancho_izq = 300
    ancho_der = ancho_util - ancho_izq - 40

    for p in PATRONES:
        h_def = alto_texto(d, p["definicion"], f_texto, ancho_der - 40)
        h_proy = alto_texto(d, "Aquí: " + p["proyecto"], f_texto, ancho_der - 40)
        alto = max(190, h_def + h_proy + 100)
        tarjeta(d, MARGEN, y, ancho_util, alto)
        # Bloque de color con nombre
        d.rounded_rectangle((MARGEN, y, MARGEN + ancho_izq, y + alto), radius=22, fill=p["color"])
        d.rectangle((MARGEN + ancho_izq - 24, y, MARGEN + ancho_izq, y + alto), fill=p["color"])
        d.text((MARGEN + 28, y + 28), p["nombre"], font=f_nombre, fill="#FFFFFF")
        d.text((MARGEN + 28, y + 74), p["alias"], font=buscar_fuente("Medium", 20), fill="#FFFFFFDD")
        d.rounded_rectangle((MARGEN + 28, y + alto - 70, MARGEN + ancho_izq - 28, y + alto - 24), radius=22, fill="#FFFFFF2E")
        texto_centrado(d, MARGEN + ancho_izq // 2, y + alto - 58, p["clave"], buscar_fuente("Bold", 20), "#FFFFFF")
        # Contenido
        x0 = MARGEN + ancho_izq + 30
        d.text((x0, y + 24), "¿Qué hace?", font=f_chico, fill=p["color"])
        yy = dibujar_parrafo(d, x0, y + 48, p["definicion"], f_texto, ancho_der - 40, COLOR_TEXTO)
        d.text((x0, yy + 12), "EN ESTE PROYECTO", font=f_chico, fill=p["color"])
        dibujar_parrafo(d, x0, yy + 36, p["proyecto"], f_texto, ancho_der - 40, COLOR_SUAVE)
        y += alto + 22

    # Tabla comparativa de preguntas guía
    y += 8
    d.text((MARGEN, y), "¿CUÁL USO?  PREGUNTA GUÍA", font=f_etiqueta, fill=COLOR_SUAVE)
    y += 40
    ancho_chip = (ancho_util - 4 * 16) // 5
    h_chip = 120
    for i, p in enumerate(PATRONES):
        x0 = MARGEN + i * (ancho_chip + 16)
        d.rounded_rectangle((x0, y, x0 + ancho_chip, y + h_chip), radius=18, fill=p["color"] + "1A",
                            outline=p["color"], width=2)
        texto_centrado(d, x0 + ancho_chip // 2, y + 14, p["nombre"], buscar_fuente("Bold", 17), p["color"])
        yy = y + 46
        for renglon in envolver(d, p["pregunta"], buscar_fuente("Regular", 15), ancho_chip - 24):
            texto_centrado(d, x0 + ancho_chip // 2, yy, renglon, buscar_fuente("Regular", 15), COLOR_TEXTO)
            yy += 21
    y += h_chip + 40

    d.text((MARGEN, y), "Sistema de gestión de soporte técnico para laboratorios de informática · Patrones creacionales en Java",
           font=f_pie, fill=COLOR_SUAVE)
    d.text((MARGEN, y + 26), "Referencia conceptual: Gamma, Helm, Johnson y Vlissides (1994). Design Patterns.",
           font=f_pie, fill=COLOR_SUAVE)
    y += 80

    lienzo = lienzo.crop((0, 0, ANCHO, y))
    ruta = os.path.join(CARPETA_SALIDA, "00-resumen-patrones-creacionales.png")
    lienzo.save(ruta)
    print("Generada:", os.path.relpath(ruta, RAIZ))


# ----------------------------------------------------------------------------
# Programa principal
# ----------------------------------------------------------------------------
if __name__ == "__main__":
    os.makedirs(CARPETA_SALIDA, exist_ok=True)
    generar_resumen()
    for patron in PATRONES:
        generar_patron(patron)
    print("Infografías listas en", os.path.relpath(CARPETA_SALIDA, RAIZ))

#!/usr/bin/env bash
# Ejecuta el flujo agéntico automatizable con compuertas de calidad.
# Si una compuerta falla, el script se detiene (set -e) y no se genera la documentación.
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== Compuerta 1: compilación ==";            ./scripts/compilar.sh
echo "== Compuerta 2: pruebas automáticas ==";    ./scripts/probar.sh
echo "== Compuerta 3: casos de uso ==";           ./scripts/ejecutar.sh > /dev/null && echo "Casos de uso ejecutados sin errores."
echo "== Documentación visual: UML ==";           python3 herramientas/generar_uml.py
echo "== Documentación visual: infografías ==";   python3 herramientas/generar_infografias.py
echo "Flujo terminado correctamente."

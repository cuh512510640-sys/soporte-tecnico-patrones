#!/usr/bin/env bash
# Ejecuta todas las pruebas automáticas (termina con error si alguna falla).
set -euo pipefail
cd "$(dirname "$0")/.."
[ -d out/test ] || ./scripts/compilar.sh
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out/main:out/test mx.edu.soporte.pruebas.EjecutorPruebas

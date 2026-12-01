#!/usr/bin/env bash
# Ejecuta los casos de uso. Ejemplos:
#   ./scripts/ejecutar.sh               (todos)
#   ./scripts/ejecutar.sh builder       (solo uno)
set -euo pipefail
cd "$(dirname "$0")/.."
[ -d out/main ] || ./scripts/compilar.sh
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out/main mx.edu.soporte.Principal "$@"

#!/usr/bin/env bash
# Compila el código fuente principal y las pruebas hacia la carpeta "out".
# Requiere un JDK 17 o superior (comando javac).
set -euo pipefail
cd "$(dirname "$0")/.."

rm -rf out && mkdir -p out/main out/test

# Si no existe el comando "javac" se usa el módulo del compilador incluido en el JDK/JRE.
if command -v javac >/dev/null 2>&1; then
  COMPILADOR=(javac)
else
  COMPILADOR=(java -m jdk.compiler/com.sun.tools.javac.Main)
fi

"${COMPILADOR[@]}" -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
"${COMPILADOR[@]}" -encoding UTF-8 -cp out/main -d out/test $(find src/test/java -name "*.java")
echo "Compilación terminada correctamente."

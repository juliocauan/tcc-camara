#!/usr/bin/env bash

set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
JLINK="${JAVA_HOME:+$JAVA_HOME/bin/}jlink"

TEMURIN_WINDOWS=OpenJDK25U-jre_x64_windows_hotspot_25.0.5.1_2.zip
TEMURIN_WINDOWS_URL="https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2/$TEMURIN_WINDOWS"
TEMURIN_WINDOWS_SHA256=3260a1b9899f30ac80d737daafc053042c525249f52d066101fbf81d78d73f25

MODULOS=java.base,java.compiler,java.desktop,java.instrument,java.logging,java.management,java.naming,\
java.net.http,java.prefs,java.rmi,java.scripting,java.security.jgss,java.sql,java.xml,jdk.crypto.ec,\
jdk.jfr,jdk.management,jdk.net,jdk.unsupported,jdk.zipfs

case "$(uname -s)" in
  Linux) atual=linux-amd64 ;;
  Darwin) atual=darwin ;;
  MINGW* | MSYS* | CYGWIN*) atual=windows-amd64 ;;
  *) echo "Plataforma não suportada: $(uname -s)" >&2; exit 1 ;;
esac
plataforma="${1:-$atual}"

case "$plataforma" in
  linux-amd64) so=linux ;;
  windows-amd64) so=win ;;
  darwin) so=mac ;;
  *) echo "Plataforma inválida: $plataforma" >&2; exit 1 ;;
esac
SAIDA="$RAIZ/desktop/build/runtimes/$so/jre"
rm -rf "$SAIDA"

if [[ "$plataforma" == "$atual" ]]; then
  "$JLINK" \
    --add-modules "$MODULOS" \
    --strip-debug \
    --no-header-files \
    --no-man-pages \
    --compress=zip-6 \
    --output "$SAIDA"
elif [[ "$plataforma" == windows-amd64 ]]; then
  CACHE="$RAIZ/desktop/build/cache"
  arquivo="$CACHE/$TEMURIN_WINDOWS"
  mkdir -p "$CACHE"
  if [[ ! -f "$arquivo" ]]; then
    echo "Baixando $TEMURIN_WINDOWS..."
    curl -fL --progress-bar -o "$arquivo.part" "$TEMURIN_WINDOWS_URL"
    mv "$arquivo.part" "$arquivo"
  fi
  echo "$TEMURIN_WINDOWS_SHA256  $arquivo" | sha256sum --check --status \
    || { echo "Checksum inválido: apague $arquivo e tente de novo." >&2; exit 1; }
  temporario="$(mktemp -d)"
  unzip -q "$arquivo" -d "$temporario"
  mkdir -p "$(dirname "$SAIDA")"
  mv "$temporario"/*/ "$SAIDA"
  rm -rf "$temporario"
else
  echo "Gere o JRE de $plataforma rodando este script nessa plataforma." >&2
  exit 1
fi

echo "JRE ($plataforma) gerado em $SAIDA ($(du -sh "$SAIDA" | cut -f1))"

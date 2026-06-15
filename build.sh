#!/usr/bin/env bash
set -euo pipefail

ASM_VER=9.7.1
ASM_JAR=build/asm.jar

mkdir -p build/classes
[ -f "$ASM_JAR" ] || curl -fsSL -o "$ASM_JAR" \
  "https://repo1.maven.org/maven2/org/ow2/asm/asm/${ASM_VER}/asm-${ASM_VER}.jar"
unzip -o -q "$ASM_JAR" -d build/asm
javac --release 17 -cp "$ASM_JAR" -d build/classes src/SimFixAgent.java
jar cfm sim-fix-agent.jar manifest.txt -C build/classes . -C build/asm org

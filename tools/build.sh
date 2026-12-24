#!/bin/sh
# Build with Git Bash: out/shift-wheel-track-height (folder) and out/<id>-<version>.zip (for Patchbay's Add Mod).
# PATCHBAY: the Patchbay install folder. JAVA_BIN: a JDK's bin folder (default: from PATH). BITWIG_BIN: optional.
set -e
cd "$(dirname "$0")/.."
P="${PATCHBAY:?set PATCHBAY to your Patchbay install folder}"
J="${JAVA_BIN:-$(dirname "$(command -v javac)")}"
BW="${BITWIG_BIN:-C:/Program Files/Bitwig Studio/bin}"
R="$(pwd -W)"; ID=shift-wheel-track-height; O=out/$ID
rm -rf dev/classes dev/test dev/hooks.json "$O"; mkdir -p dev/classes dev/test "$O"
[ -f dev/bitwig-compile.jar ] || "$J/java" -jar "$P/modkit/bml-modkit.jar" compile-jar "$BW/bitwig.jar" dev/bitwig-compile.jar
printf -- '-cp\n"%s"\n' "$R/dev/bitwig-compile.jar;$BW/libs.jar;$P/modkit/bml-api.jar" > dev/cp.args
"$J/javac" --release 21 -proc:none -encoding UTF-8 -implicit:none @dev/cp.args -d dev/classes $(find src -name '*.java')
"$J/javac" --release 21 -encoding UTF-8 -cp dev/classes -d dev/test $(find test -name '*.java')
"$J/java" -cp "dev/classes;dev/test" io.github.axyom.trackheight.HeightStepsTest
"$J/java" -jar "$P/modkit/bml-modkit.jar" finish dev/classes dev/hooks.json "$BW/bitwig.jar" "$BW/libs.jar"
"$J/jar" --create --file "$O/helper.jar" -C dev/classes .
python tools/manifest.py mod.json dev/hooks.json "$O/mod.json"
cp README.md LICENSE build.json "$O/"; cp -r src "$O/"
rm -f out/*.zip
python -c "import json,shutil;m=json.load(open('mod.json',encoding='utf-8'))['mod'];shutil.make_archive('out/'+m['id']+'-'+m['version'],'zip','out',m['id'])"
echo BUILD_OK

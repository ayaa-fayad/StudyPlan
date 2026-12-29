#!/usr/bin/env bash
# Compile (si besoin) puis lance le backend Java. Usage : ./run.sh
set -e
cd "$(dirname "$0")"

SEP=":"
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) SEP=";" ;;
esac

mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
exec java -Dfile.encoding=UTF-8 -cp "out${SEP}lib/*" com.studyplan.backend.Main

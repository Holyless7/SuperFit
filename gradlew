#!/bin/sh
# Учебный скрипт: при первом запуске скачивает официальный Gradle Wrapper.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
JAR="$ROOT/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$JAR" ]; then
  curl -fL 'https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar' -o "$JAR.tmp"
  mv "$JAR.tmp" "$JAR"
fi
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
cd "$ROOT"
exec "$JAVA" -classpath "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"

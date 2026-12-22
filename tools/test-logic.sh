#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
BASE=app/src/main/java/com/example/superfit
TEMP=$(mktemp -d)
trap 'rm -rf "$TEMP"' EXIT
kotlinc "$BASE/data/Models.kt" "$BASE/data/SeedProducts.kt" "$BASE/logic/NutritionCalculator.kt" "$BASE/logic/AchievementCalculator.kt" tools/LogicSmoke.kt -include-runtime -d "$TEMP/logic.jar"
java -jar "$TEMP/logic.jar"

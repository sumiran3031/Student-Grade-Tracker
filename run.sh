#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────
#  run.sh — build and launch Student Grade Tracker
# ─────────────────────────────────────────────────────────────
set -euo pipefail

echo "🔨  Building..."
mvn -q clean package -DskipTests

echo "✅  Build complete. Starting app..."
echo ""
java -jar target/grade-tracker-jar-with-dependencies.jar "$@"

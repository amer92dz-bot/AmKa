#!/usr/bin/env bash
set -euo pipefail

PORT="${FIRESTORE_EMULATOR_PORT:-8787}"
HOST="127.0.0.1"
LOG_FILE="/tmp/amka_firestore_emulator_${PORT}.log"

java -jar /opt/firebase-emulators/cloud-firestore-emulator-v1.22.0.jar \
  --host="$HOST" \
  --port="$PORT" >"$LOG_FILE" 2>&1 &
EMU_PID=$!

cleanup() {
  kill "$EMU_PID" 2>/dev/null || true
  wait "$EMU_PID" 2>/dev/null || true
}
trap cleanup EXIT

for _ in $(seq 1 30); do
  if grep -q "Dev App Server is now running" "$LOG_FILE" 2>/dev/null; then
    break
  fi
  sleep 0.5
done

if ! grep -q "Dev App Server is now running" "$LOG_FILE" 2>/dev/null; then
  echo "Firestore Emulator failed to start:" >&2
  cat "$LOG_FILE" >&2
  exit 1
fi

export FIRESTORE_EMULATOR_HOST="${HOST}:${PORT}"
export NODE_PATH="/usr/local/lib/node_modules:/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules"

node --test "$(dirname "$0")/stage_c_verification.test.cjs"

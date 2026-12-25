#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
PID_FILE="$ROOT/.run/app.pid"

if [ ! -f "$PID_FILE" ]; then
  echo "실행 중인 앱이 없습니다."
  exit 0
fi

PID="$(cat "$PID_FILE")"
if kill -0 "$PID" 2>/dev/null; then
  kill "$PID"
  for _ in $(seq 1 20); do
    if ! kill -0 "$PID" 2>/dev/null; then
      break
    fi
    sleep 0.25
  done
  echo "■ 중지됨 (PID $PID)"
else
  echo "이미 중지된 프로세스입니다. (PID $PID)"
fi

rm -f "$PID_FILE"

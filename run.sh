#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
JAVA_HOME="${JAVA_HOME:-$HOME/.local/opt/jdk-21.0.13.1+2/Contents/Home}"
JAR="$ROOT/backend/target/spring-vue-demo-1.0.0.jar"
RUN_DIR="$ROOT/.run"
PID_FILE="$RUN_DIR/app.pid"
LOG_FILE="$RUN_DIR/app.log"

if [ ! -f "$JAR" ]; then
  echo "빌드 결과물이 없습니다. 먼저 ./build.sh 를 실행해 주세요." >&2
  exit 1
fi

mkdir -p "$RUN_DIR"

if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
  echo "이미 실행 중입니다. (PID $(cat "$PID_FILE")) → http://localhost:8080"
  exit 0
fi

if lsof -nP -iTCP:8080 -sTCP:LISTEN >/dev/null 2>&1; then
  echo "포트 8080을 다른 프로세스가 사용 중입니다." >&2
  lsof -nP -iTCP:8080 -sTCP:LISTEN >&2
  exit 1
fi

nohup "$JAVA_HOME/bin/java" -jar "$JAR" > "$LOG_FILE" 2>&1 < /dev/null &
PID=$!
echo "$PID" > "$PID_FILE"

for _ in $(seq 1 40); do
  if curl -fsS http://localhost:8080/api/hello >/dev/null 2>&1; then
    echo "✔ 실행 중: http://localhost:8080 (PID $PID)"
    exit 0
  fi
  if ! kill -0 "$PID" 2>/dev/null; then
    break
  fi
  sleep 0.5
done

echo "서버 시작에 실패했습니다. 로그:" >&2
tail -30 "$LOG_FILE" >&2
exit 1

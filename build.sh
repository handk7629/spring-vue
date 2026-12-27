#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"

JAVA_HOME="${JAVA_HOME:-$HOME/.local/opt/jdk-21.0.13.1+2/Contents/Home}"
NODE_BIN="${NODE_BIN:-$HOME/.local/opt/node-v22.24.0-darwin-arm64/bin}"
MAVEN_BIN="${MAVEN_BIN:-$HOME/.local/opt/apache-maven-3.9.16/bin}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$NODE_BIN:$MAVEN_BIN:$PATH"

echo "▶ Vue 프론트엔드 빌드"
cd "$ROOT/frontend"
if [ ! -d node_modules ]; then
  npm install
fi
npm run build

echo "▶ Vue 빌드 결과물을 Spring Boot 정적 리소스로 복사"
rm -rf "$ROOT/backend/src/main/resources/static"
mkdir -p "$ROOT/backend/src/main/resources/static"
cp -R "$ROOT/frontend/dist/." "$ROOT/backend/src/main/resources/static/"

echo "▶ Spring Boot 패키지 빌드"
cd "$ROOT/backend"
mvn -B -DskipTests package

echo "✔ 빌드 완료: $ROOT/backend/target/spring-vue-demo-1.0.0.jar"

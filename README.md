# Spring × Vue 할 일 페이지

Spring Boot 3.5(Java 21) + Vue 3(Vite)로 만든 아주 간단한 할 일 웹페이지입니다.
프론트엔드 빌드 결과물이 Spring Boot 정적 리소스에 포함되어, **단일 서버로 `http://localhost:8080`** 에서 서비스됩니다.

## 실행 방법

```bash
cd ~/git/spring-vue-demo

./run.sh     # 빌드된 jar 를 백그라운드로 실행 (http://localhost:8080)
./stop.sh    # 서버 중지
./build.sh   # Vue 빌드 + Spring Boot jar 재빌드
```

- 실행 로그: `.run/app.log`
- PID 파일: `.run/app.pid`
- 이 환경에는 Java/Node/Maven이 없어서 `~/.local/opt` 아래에 로컬 도구를 설치해 두었습니다. 스크립트가 자동으로 해당 경로를 사용합니다.

## 주요 기능

- Spring Boot API 연결 상태와 서버 시간 표시 (`GET /api/hello`)
- 할 일 목록 조회 / 추가 / 완료 토글 / 삭제
  - `GET /api/todos`
  - `POST /api/todos` — `{ "title": "..." }`
  - `PATCH /api/todos/{id}` — `{ "completed": true }`
  - `DELETE /api/todos/{id}`
- 할 일은 메모리에 저장되므로 서버를 재시작하면 초기 목록으로 돌아갑니다.

## 프로젝트 구조

```text
spring-vue-demo/
├── backend/                         Spring Boot (Java 21, Maven)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/springvuedemo/
│       │   ├── SpringVueDemoApplication.java
│       │   └── controller/
│       │       ├── HelloController.java
│       │       └── TodoController.java
│       └── resources/
│           ├── application.properties
│           └── static/              Vue 빌드 결과물 (Vite가 생성)
├── frontend/                        Vue 3 + Vite
│   ├── index.html
│   ├── vite.config.js
│   └── src/
│       ├── main.js
│       ├── App.vue
│       └── style.css
├── build.sh
├── run.sh
└── stop.sh
```

## 개발 모드 (선택)

포트 8080에 백엔드만 띄우고, 5173에서 Vite 개발 서버를 실행하면 `/api` 요청이 8080으로 프록시됩니다.

```bash
# 터미널 1: 백엔드
export JAVA_HOME="$HOME/.local/opt/jdk-21.0.13.1+2/Contents/Home"
export PATH="$JAVA_HOME/bin:$HOME/.local/opt/apache-maven-3.9.16/bin:$PATH"
cd ~/git/spring-vue-demo/backend
mvn spring-boot:run

# 터미널 2: 프론트엔드
export PATH="$HOME/.local/opt/node-v22.24.0-darwin-arm64/bin:$PATH"
cd ~/git/spring-vue-demo/frontend
npm run dev
```

운영(단일 포트) 실행에서는 `./build.sh`가 `frontend`를 빌드해 `backend/src/main/resources/static`으로 복사합니다.

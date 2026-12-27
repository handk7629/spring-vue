# Spring × Vue 할 일 페이지

Spring Boot 3.5(Java 21) + Vue 3(Vite) + PostgreSQL로 만든 아주 간단한 할 일 웹페이지입니다.
Docker Compose로 **PostgreSQL / Spring Boot / Vue.js(Vite)** 세 컨테이너를 한 번에 실행할 수 있습니다.
프론트엔드는 Vite 개발 서버로 실행되고, `/api` 요청은 `VITE_API_PROXY_TARGET`(기본 `http://backend:8080`)로 프록시됩니다.

## Docker Compose로 실행

```bash
cd ~/git/spring-vue-demo
docker compose up -d --build
```

| 서비스 | 주소 | 비고 |
| --- | --- | --- |
| Vue.js (Vite) | http://localhost:5173 | `/api` → backend:8080 프록시 |
| Spring Boot | http://localhost:8080 | `GET /api/hello` 등 |
| PostgreSQL | localhost:5432 | db/user/password: `springvue` |

```bash
docker compose ps          # 상태 확인
docker compose logs -f backend
docker compose down        # 컨테이너 중지 (DB 데이터는 볼륨에 유지)
docker compose down -v     # 컨테이너 + DB 데이터(볼륨) 삭제
```

- DB 데이터는 `postgres-data` 볼륨에 저장되어 컨테이너를 다시 만들어도 유지됩니다.
- 스키마는 Hibernate `ddl-auto=update`로 생성됩니다.
- 접속 정보는 `docker-compose.yml`의 환경 변수로 바꿀 수 있습니다.

## 로컬에서 직접 실행

```bash
cd ~/git/spring-vue-demo

docker compose up -d postgres   # 로컬 실행에도 PostgreSQL 필요 (localhost:5432)
./build.sh                      # Vue 빌드 + Spring Boot jar 재빌드
./run.sh                        # 빌드된 jar 를 백그라운드로 실행 (http://localhost:8080)
./stop.sh                       # 서버 중지
```

- 실행 로그: `.run/app.log`
- PID 파일: `.run/app.pid`
- 이 환경에는 Java/Node/Maven이 없어서 `~/.local/opt` 아래에 로컬 도구를 설치해 두었습니다. 스크립트가 자동으로 해당 경로를 사용합니다.
- `run.sh`/`build.sh`는 `JAVA_HOME`, `NODE_BIN`, `MAVEN_BIN` 환경 변수로 경로를 덮어쓸 수 있습니다.
- DB 접속 정보는 `SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`로 바꿀 수 있습니다. 기본값은 `jdbc:postgresql://localhost:5432/springvue`, `springvue` / `springvue`입니다.

## 주요 기능

- Spring Boot API 연결 상태와 서버 시간 표시 (`GET /api/hello`)
- 할 일 목록 조회 / 추가 / 완료 토글 / 삭제
  - `GET /api/todos`
  - `POST /api/todos` — `{ "title": "..." }`
  - `PATCH /api/todos/{id}` — `{ "completed": true }`
  - `DELETE /api/todos/{id}`
- 할 일은 PostgreSQL에 저장되며, DB가 비어 있으면 초기 목록 3개를 자동으로 넣습니다.

## 프로젝트 구조

```text
spring-vue-demo/
├── docker-compose.yml               PostgreSQL + Spring Boot + Vue(Vite)
├── backend/                         Spring Boot (Java 21, Maven)
│   ├── Dockerfile                   멀티스테이지 빌드 → JRE 실행
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/springvuedemo/
│       │   ├── SpringVueDemoApplication.java
│       │   ├── controller/
│       │   │   ├── HelloController.java
│       │   │   └── TodoController.java
│       │   └── todo/
│       │       ├── TodoEntity.java
│       │       ├── TodoDataInitializer.java
│       │       └── TodoRepository.java
│       └── resources/
│           ├── application.properties
│           └── static/              Vue 빌드 결과물 (build.sh가 복사)
├── frontend/                        Vue 3 + Vite
│   ├── Dockerfile                   node 이미지 + Vite 개발 서버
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
# 터미널 1: PostgreSQL + 백엔드
docker compose up -d postgres
./build.sh
./run.sh

# 터미널 2: 프론트엔드
export PATH="$HOME/.local/opt/node-v22.24.0-darwin-arm64/bin:$PATH"
cd ~/git/spring-vue-demo/frontend
npm run dev
```

운영(단일 포트) 실행에서는 `./build.sh`가 `frontend`를 빌드해 `backend/src/main/resources/static`으로 복사합니다.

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

## 로컬 빌드 (선택)

Docker 없이 jar를 직접 빌드할 수 있습니다. PostgreSQL은 필요합니다.

```bash
cd ~/git/spring-vue-demo

docker compose up -d postgres   # 로컬 실행에도 PostgreSQL 필요 (localhost:5432)
./build.sh                      # Vue 빌드 + Spring Boot jar 재빌드
java -jar backend/target/spring-vue-demo-1.0.0.jar
```

- `./build.sh`는 Vue 빌드 결과물을 `backend/src/main/resources/static`으로 복사한 뒤 Spring Boot jar를 만듭니다.
- `build.sh`는 `JAVA_HOME`, `NODE_BIN`, `MAVEN_BIN` 환경 변수로 도구 경로를 덮어쓸 수 있습니다.
- DB 접속 정보는 `SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`로 바꿀 수 있습니다. 기본값은 `jdbc:postgresql://localhost:5432/springvue`, `springvue` / `springvue`입니다.

## 개발 모드 (선택)

```bash
# 터미널 1: PostgreSQL + Spring Boot(8080)
docker compose up -d db backend

# 터미널 2: 프론트엔드 Vite 개발 서버(5173)
cd ~/git/spring-vue-demo/frontend
npm install
npm run dev
```

Vite 5173에서 `/api` 요청은 8080 백엔드로 프록시됩니다.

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
├── build.sh                         로컬 jar 빌드 (선택)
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
└── frontend/                        Vue 3 + Vite
    ├── Dockerfile                   node 이미지 + Vite 개발 서버
    ├── index.html
    ├── vite.config.js
    └── src/
        ├── main.js
        ├── App.vue
        └── style.css
```

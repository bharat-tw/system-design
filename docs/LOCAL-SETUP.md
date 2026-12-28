# Local setup

## Prerequisites

- JDK 21 and Maven 3.9+
- Node.js 20.19+ and npm
- Docker Desktop / Docker Compose

## Start services

From the repository root:

```sh
docker compose up -d
```

This runs PostgreSQL at `localhost:5432` and Redis at `localhost:6379`. The default local credentials are intentionally disposable development values and must never be reused in production.

## Run the backend

```sh
cd backend
mvn test
mvn spring-boot:run
```

Flyway creates the schema automatically. The API runs on port 8080. Open `http://localhost:8080/swagger-ui.html` and check `http://localhost:8080/actuator/health`.

## Run the React demo

```sh
cd frontend
cp .env.example .env.local
npm ci
npm run dev
```

Open `http://localhost:5173`. The Vite app calls `VITE_API_BASE_URL` (defaults to `http://localhost:8080`). No backend behavior is mocked in the UI.

## Configuration

Backend variables are documented in `backend/.env.example`. The `DATABASE_URL` value must be a JDBC URL (`jdbc:postgresql://...`), not a browser-exposed variable. Use secret environment settings in deployment. `CORS_ALLOWED_ORIGINS` is a comma-separated origin allowlist. `PUBLIC_BASE_URL` is used to return shareable URLs; set it to the API's public domain outside local dev.

Frontend only needs the public `VITE_API_BASE_URL` in `frontend/.env.example`. Vite variables are compiled into the browser bundle and are never secret.

## Run tests

```sh
cd backend && mvn test
cd ../frontend && npm ci && npm run build
```

The integration journey uses a disposable PostgreSQL Testcontainer and skips when Docker is unavailable. Redis is mocked in that integration test; Redis cache behavior is covered in unit tests. Run Docker Desktop before testing to execute the PostgreSQL integration test.


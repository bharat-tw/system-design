# Java Backend Engineering Toolkit — Project 01: URL Shortener

A Java 21 / Spring Boot 3 backend and React + TypeScript interactive demo, kept in separate `backend/` and `frontend/` folders. The browser UI sends requests to a real configured backend; it does not fabricate successful API behavior. When no backend is configured or reachable, it shows the connection error.

## Status

**Deployed and API smoke-tested.** Public React demo: [topmate-url-shortener.vercel.app](https://topmate-url-shortener.vercel.app). Spring Boot API: [Railway health](https://url-shortener-api-production-064a61f5.up.railway.app/actuator/health). Verified health, Swagger route, Vercel-origin CORS, create (201), redirect (302), click analytics (incremented), and recent-link history against the hosted services. This verifies the actual frontend/backend deployment path, though no automated real-browser test has been added.

## Repository map

- `backend/` — Spring Boot REST API, validation, security/CORS, JPA, Flyway migration, Redis redirect cache, unit/integration tests and Dockerfile.
- `frontend/` — responsive React dashboard, real API playground, architecture/API/implementation-guide pages, Vercel configuration.
- `docker-compose.yml` — local PostgreSQL and Redis.
- `postman/URL-Shortener.postman_collection.json` — importable API collection.
- `docs/` — architecture, API, local setup, deployment and interview guide.

## Quick start

Requirements: Java 21, Maven 3.9+, Node 20.19+ and Docker Compose.

1. Start dependencies from the repository root: `docker compose up -d`.
2. Start the API: `cd backend && mvn spring-boot:run`.
3. In a second terminal: `cd frontend && cp .env.example .env.local && npm ci && npm run dev`.
4. Open the Vite URL (normally `http://localhost:5173`). Swagger UI is at `http://localhost:8080/swagger-ui.html`.
5. Create a link and test it. The API response, recent-link list, redirect and analytics are served by the Spring API and PostgreSQL.

For exact configuration, testing and deployment steps, see [`docs/LOCAL-SETUP.md`](docs/LOCAL-SETUP.md) and [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md).

## Verification

- Backend: `cd backend && mvn test` (unit tests plus a Testcontainers PostgreSQL journey test; the integration test skips if Docker is unavailable).
- Frontend: `cd frontend && npm ci && npm run build && npm audit`.
- API: import the Postman collection or use the Swagger UI.
- Production completion: the remote API smoke tests passed; use `docs/DEPLOYMENT.md` for repeat verification after future deploys.

## Security and honest demo behavior

No database credentials or private keys belong in the Vite app. `VITE_API_BASE_URL` is a public endpoint, not a secret. The demo currently permits unauthenticated URL creation and is not protected against public abuse; apply throttling, abuse controls and a privacy/legal review before broad public exposure. The CORS origin list should be restricted to the deployed Vercel domain.

## License

See [`LICENSE`](LICENSE). The license grants source-use rights to the original purchaser and explicitly disallows redistribution/resale of the packaged source. Update the product terms and obtain legal review before commercial sale.


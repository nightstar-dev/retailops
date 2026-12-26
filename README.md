# RetailOps

**Nightstar Dev by Josue Noukeu — Learn. Build. Automate. Improve.**

Independent full-stack learning project for fictional retail product and stock management. Not affiliated with any retailer.

## Status

Review branch: product list/create/edit/delete, validation, a local token gate, SQL migration, React catalog, Docker Compose and CI definitions are implemented in source. Backend integration and frontend build passed on the earlier reviewed commit; the updated frontend lockfile passed local lint, two tests, build and an npm audit with zero reported findings on 26 December 2026. Docker/browser checks are defined in CI; inspect the latest run before claiming success. Checkout, sales reporting, multi-user access and production deployment are not implemented.

## Architecture

```mermaid
flowchart LR
    UI[React catalog] -->|local API token| API[Spring MVC]
    API --> S[Product service]
    S --> R[JPA repository]
    R --> DB[(PostgreSQL)]
    F[Flyway migration] --> DB
```

Java 21, Spring Boot 4.1.1 (declared), Spring Data JPA, Flyway, PostgreSQL, React 19/Vite, Maven, Docker.

## Local development

Use a fresh PostgreSQL database named `retailops_v2` (do not point Flyway at an existing unversioned schema). Back up the earlier development database separately. Set DB_URL, DB_USER, DB_PASSWORD and RETAILOPS_API_TOKEN in the backend process environment. Generate a random URL-safe token of 32–128 characters; never commit it. The example file lists variable names, not real secrets.

```bash
cd backend/backend
./mvnw spring-boot:run
```

Windows: use `.\mvnw.cmd spring-boot:run`. In another terminal:

```bash
cd frontend
npm ci
npm run dev
```

Enter the same token into the local UI. The UI holds it in memory only. Vite proxies /api to the backend. No real store data.

Alternatively copy `.env.example` to `.env`, set a fresh password and token, then run `docker compose up --build` at the repository root and visit http://127.0.0.1:8081. The application is bound to loopback; the database and backend are not published as host ports. Compose uses a local demo DB owner, not a production least-privilege deployment.

## Endpoints

GET /api/health is public on localhost. All /api/products operations require the X-Nightstar-Token header: GET list and /{id}, POST create, PUT /{id} update, DELETE /{id}. Invalid data returns 400, duplicate barcode 409, absent record 404.

## Quality

CI defines Java verification against a disposable PostgreSQL service and frontend lint, Node tests and build. Run `npm test` in frontend. Backend integration tests require a **separate disposable database** and the test token `retailops-ci-test-token-000000000000` (test-only fixed value). Run the backend Maven wrapper with verify. CI also blocks high/critical npm audit findings and starts an isolated Docker Compose stack for a browser CRUD smoke test. Inspect actual Actions results for the current commit.

## Roadmap

Stock operations with audit history, checkout simulation, production identity, role-based access, scalable pagination, observability and cloud release after verified tests.

Security: local demonstration only. Rotate any credentials committed previously. Token authentication is not production identity management. No license selected.

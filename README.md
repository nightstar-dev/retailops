# RetailOps

**Nightstar Dev by Josue Noukeu — Learn. Build. Automate. Improve.**

RetailOps is an independent full-stack learning project exploring fictional retail product management, inventory and simulated checkout workflows. It is not affiliated with any retailer.

## Project status

Early prototype. A React UI scaffold, a Spring Boot backend, a product model and a read-only product API are present. This review branch corrects persistence annotations and repository typing and externalizes credentials. Runtime verification is pending. Product creation, inventory transactions, checkout and reporting are not implemented.

## Technology stack

- Java 21, Spring Boot 4.1.1 (declared), Spring Web MVC and Spring Data JPA
- PostgreSQL and Maven Wrapper
- React 19, JavaScript, Vite and ESLint

## Architecture

```text
frontend/ (React UI — not yet connected)
backend/backend/ (Spring Boot)
  ProductController -> ProductService -> ProductRepository -> PostgreSQL
```

## API in source

| Method | Path | Purpose |
| --- | --- | --- |
| GET | /api/health | Basic backend status |
| GET | /api/products | Product listing |

## Local setup (pending runtime verification)

Prerequisites: JDK 21, PostgreSQL, npm and a compatible Node.js version. Create a local database named `retailops` and a dedicated database user with only the permissions needed for this local demo.

Set `DB_URL`, `DB_USER` and `DB_PASSWORD` in the backend process environment. See `.env.example` for names and a non-secret example. Spring Boot does not load that file automatically. Never commit your password or reuse previously exposed credentials.

```bash
cd backend/backend
./mvnw spring-boot:run
```

Windows: run `.\mvnw.cmd spring-boot:run` in PowerShell instead. The backend is configured to bind to 127.0.0.1. The schema update setting is for local development only.

In another terminal:

```bash
cd frontend
npm ci
npm run dev
```

Open the local URL printed by Vite. Verify the backend separately at `http://127.0.0.1:8080/api/health` and `/api/products`.

## Roadmap

- Verify startup and add automated tests.
- Connect the frontend to the product API.
- Implement validated product CRUD and inventory workflows.
- Introduce migrations, authentication, CI and container-based development.
- Explore simulated checkout and sales reporting.

Use only fictional data. Authentication is not implemented; do not expose this prototype to the public internet.

## License

No license has been selected yet.

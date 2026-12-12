# Second Brain — Backend

A personal knowledge management REST API built with Java 17, Spring Boot, Spring MVC, Spring Data JPA/Hibernate, and MySQL.

## Features

- Create, list, update, and delete notes
- Search notes by title
- Pagination and sorting
- Create tags, list tags, and associate tags with notes
- Request validation and centralized exception handling
- Health endpoint at `/` and `/health`
- Environment-based port, database, connection-pool, and CORS configuration

## Run locally

Requires Java 17+ and MySQL.

1. Create a database named `second_brain`.
2. Configure `DB_USERNAME` and `DB_PASSWORD` (and optionally `DB_URL`).
3. Run the application:

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. Sample requests are in [requests.http](requests.http).

## Configuration

- `PORT` — HTTP port (defaults to `8080`)
- `DB_URL` — JDBC URL (defaults to local MySQL database `second_brain`)
- `DB_USERNAME` / `DB_PASSWORD` — database credentials
- `DB_POOL_SIZE` — Hikari connection pool size (defaults to `5`)
- `DDL_AUTO` — Hibernate schema mode (defaults to `update`)
- `CORS_ALLOWED_ORIGINS` — comma-separated allowed browser origins

## Tests

Run `./mvnw test` (Windows: `.\mvnw.cmd test`). Tests use an in-memory H2 database, so no local MySQL server is needed.

## Current scope

This backend has no authentication or authorization yet. Do not expose personal or confidential notes through a public deployment.

# Second Brain

A personal knowledge management backend built with Java, Spring Boot,
Spring Data JPA/Hibernate, and MySQL.

## Features
- Create, list, update, and delete notes
- Search notes by title
- Pagination and sorting
- Note-to-tag relationships
- Request validation and centralized error handling
- Controller, Service, Repository, and DTO layers

## Run locally
Requires Java 17+ and MySQL.
Create a database named second_brain.
Set DB_USERNAME and DB_PASSWORD as environment variables.
Run: .\mvnw.cmd spring-boot:run

Configuration is environment driven (`server.port=${PORT:8080}`,
`spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/second_brain}`,
`CORS_ALLOWED_ORIGINS`), so the same build runs locally and on a host
such as Render. See `../DEPLOYMENT.md` for the full deployment steps.

The API runs at http://localhost:8080, with a health endpoint at `/health`.
Sample requests are in requests.http.

## Test
`./mvnw test` runs against an in-memory H2 database, so no MySQL server is needed.

## Verification
Creation, title search, updating, and deletion were checked against
a local MySQL database.

## Current scope
Backend API only. Authentication and a frontend are not implemented.

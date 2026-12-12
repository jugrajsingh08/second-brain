# Second Brain — Project Walkthrough

This document describes the current implementation of Second Brain: its architecture, data model, API behavior, deployment setup, testing approach, and known limitations. It reflects the code and deployed configuration in this repository.

## 1. Project overview

Second Brain is a full-stack note and tag management application. The React and Vite frontend communicates with a Java 17 and Spring Boot REST API. The backend supports creating, listing, updating, deleting, and searching notes, as well as creating and listing tags. Spring Data JPA and Hibernate persist the data in a MySQL-compatible TiDB database.

The application includes case-insensitive search across note titles and content, server-side pagination and sorting, request validation, centralized error handling, and a health endpoint. The frontend is deployed on Vercel, the Dockerized backend on Render, and GitHub Actions runs backend tests and the frontend production build.

## 2. Architecture and request flow

```text
React UI
  |
  v
frontend/src/api.js
  |  HTTP request
  v
Spring MVC Controller
  |
  v
Service layer
  |
  v
Spring Data JPA Repository
  |
  v
Hibernate / JDBC
  |
  v
TiDB (MySQL-compatible relational database)
```

- **React UI:** collects user input and renders notes, tags, search results, sorting, and pagination.
- **API client:** centralises HTTP calls. In production, `VITE_API_BASE_URL` points to the Render API. During local development, Vite proxies `/api` to `localhost:8080`.
- **Controller:** maps HTTP routes to Java methods and delegates application work to services.
- **Service:** applies application rules, resolves tag IDs, and calls repositories.
- **Repository:** uses Spring Data JPA to query and persist entities.
- **Hibernate:** maps Java objects and associations to relational tables.
- **Database:** TiDB Cloud Starter provides a MySQL-compatible hosted database.

This separation keeps HTTP handling, application rules, and persistence responsibilities in distinct layers.

## 3. Data model

### Note

A note has an ID, title, content, and a collection of tags.

### Tag

A tag has an ID and a name.

### Relationship

A note can have multiple tags, and a tag can be attached to multiple notes. The `Note` entity maps this with `@ManyToMany` and an explicit join table:

- Join table: `note_tags`
- Note foreign key: `note_id`
- Tag foreign key: `tag_id`

A relational many-to-many relationship uses a separate table to store each note–tag association without duplicating tag records for every note.

## 4. Implementation details

### Layered backend

Controllers handle HTTP concerns, services handle application rules, and repositories handle persistence. Keeping these responsibilities separate makes the code easier to test and maintain.

### DTOs and validation

Create and update requests use request DTOs rather than binding the entity directly to every note endpoint. `@Valid` triggers Jakarta Bean Validation before the service processes the request.

### Resolving tag IDs

The frontend sends tag IDs with a note request. The service loads the corresponding tag entities before saving the note. Unknown tag IDs are rejected rather than silently ignored, preventing a note from being saved with incomplete associations. Duplicate IDs are deduplicated.

### Update semantics for tags

For an update request:
- `tagIds: null` means the request did not supply tag changes, so existing associations are kept.
- `tagIds: []` means clear all tag associations.
- A non-empty list replaces the associations after IDs are validated.

### Case-insensitive search

The repository query searches both title and content using a case-insensitive Spring Data JPA derived query. A phrase in the body of a note can therefore find it even when the phrase is not in the title.

### Pagination and sorting

The notes endpoint accepts Spring Data `Pageable` parameters, so the database query returns one page rather than requiring the frontend to download every note.

### CORS and production configuration

The backend reads allowed browser origins from `CORS_ALLOWED_ORIGINS`. The frontend reads its production API base URL from `VITE_API_BASE_URL`. These are deployment settings; database credentials remain on the backend and are not part of the frontend bundle.

## 5. API routes

| Method | Route | Purpose |
| --- | --- | --- |
| GET | `/health` | Health and version |
| GET | `/notes?page=0&size=6&sort=id,desc` | Paginated notes |
| POST | `/notes` | Create note |
| PUT | `/notes/{id}` | Update note |
| DELETE | `/notes/{id}` | Delete note |
| GET | `/notes/search?keyword=...` | Search title and content |
| GET | `/tags` | List tags |
| POST | `/tags` | Create tag |

The deployed API base URL is `https://second-brain-87gv.onrender.com`.

## 6. Live deployment

- **Frontend:** https://second-brain-uday-e0e2.vercel.app
- **Backend:** https://second-brain-87gv.onrender.com
- **Health endpoint:** https://second-brain-87gv.onrender.com/health
- **Database:** TiDB Cloud, using its MySQL-compatible interface.

The frontend is deployed from the `frontend` directory on Vercel. Render builds the backend from the Dockerfile in `second-brain`. The backend receives its port and database/CORS configuration through environment variables.

The public demo is a shared workspace without authentication or per-user isolation. Use demo data only. Do not enter personal, confidential, or sensitive information.

## 7. Testing and continuous integration

- Backend tests run with the Spring Boot test stack and H2 in test scope, so the automated test suite does not need the hosted TiDB instance.
- GitHub Actions runs backend tests and a frontend production build.
- The production smoke test verified the health indicator, tag creation, note creation with tag association, persistence after refresh, and content search.
- The backend test suite covers note and tag API workflows, including updates and deletion. The browser smoke test did not separately exercise the edit and delete buttons.

CI workflow: https://github.com/jugrajsingh08/second-brain/actions/workflows/ci.yml

## 8. Key technical concepts illustrated

**Spring Boot and dependency injection:** Spring Boot provides the application framework, configuration, REST integration, and dependency injection used to assemble controllers, services, and repositories.

**Controller and service responsibilities:** The controller maps HTTP requests and responses. The service contains application rules and coordinates repository operations.

**JPA and Hibernate:** JPA defines the persistence API and mapping model. Hibernate is the ORM implementation used here to map Java entities to database tables and execute persistence operations.

**Many-to-many relationship:** A note can have several tags, and the same tag can be reused by many notes. The `note_tags` join table stores those associations.

**Content search:** The search endpoint passes the keyword to a Spring Data JPA query that checks both the title and content, ignoring case.

**Pagination:** The API returns a requested page, limiting the amount of data transferred and processed at once.

**Local and production API configuration:** Locally, Vite proxies `/api` to Spring Boot. In production, `VITE_API_BASE_URL` points directly to the Render service.

**Container deployment:** Render builds the Java application from the repository's Dockerfile and starts the packaged JAR. Render supplies the port; database connection details are configured as environment variables.

**Hosted database connection:** The backend uses the MySQL JDBC driver and a TLS-enabled JDBC URL to connect to TiDB Cloud. The generated TiDB username must be copied in full.

## 9. Current scope and future improvements

- Authentication, authorization, and per-user workspace isolation are not implemented.
- The public demo is shared; visitors can modify its records.
- The database schema is currently managed by Hibernate using the configured DDL mode; a migration tool is not included.
- The live browser smoke test covered create, tag association, refresh persistence, and search. Edit and delete are implemented and covered by backend tests, but were not part of that browser smoke test.

Potential next improvements include adding authentication and per-user data ownership before supporting multiple real users, introducing database migrations, expanding integration tests against a production-like database, and adding more detailed monitoring.

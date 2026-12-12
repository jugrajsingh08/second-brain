# Second Brain — Interview Guide

Use this guide to prepare an honest, clear walkthrough of the implementation. It describes the code that is currently in this repository; it is not a claim that authentication or multi-user functionality exists.

## 1. Project pitch (about 60–90 seconds)

> Second Brain is a full-stack note and tag management application. I built the frontend with React and Vite, and the backend with Java 17 and Spring Boot. The backend exposes REST APIs for creating, listing, updating, deleting, and searching notes, as well as managing tags. I used Spring Data JPA and Hibernate to persist the entities in a MySQL-compatible TiDB database. Notes and tags have a many-to-many relationship through a join table. The application supports case-insensitive search across both note titles and content, along with server-side pagination and sorting. I deployed the frontend on Vercel and the Dockerized backend on Render, with GitHub Actions running backend tests and the frontend build.

Do not memorise this word-for-word. Be ready to explain each sentence and point to the relevant code.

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
- **Controller:** maps HTTP routes to Java methods and delegates business work to services.
- **Service:** applies application rules, resolves tag IDs, and calls repositories.
- **Repository:** uses Spring Data JPA to query and persist entities.
- **Hibernate:** maps Java objects and associations to relational tables.
- **Database:** TiDB Cloud Starter provides a MySQL-compatible hosted database.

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

**Why a join table?** A relational many-to-many relationship needs a separate table to store each note–tag association without duplicating tag records for every note.

## 4. Important implementation decisions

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

The repository query searches both title and content using a case-insensitive Spring Data JPA derived query. That is why a phrase in the body of a note can find it even when the phrase is not in the title.

### Pagination and sorting

The notes endpoint accepts Spring Data `Pageable` parameters, so the database query returns one page rather than requiring the frontend to download every note.

### CORS and production configuration

The backend reads allowed browser origins from `CORS_ALLOWED_ORIGINS`. The frontend reads its production API base URL from `VITE_API_BASE_URL`. These are deployment settings, not hard-coded secrets.

## 5. API routes to know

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

## 6. Live demo walkthrough

Live app: https://second-brain-uday-e0e2.vercel.app

If the URL shows a Vercel login page to an interviewer, the project's Deployment Protection scope likely includes production. Set it to **Standard Protection** so the production domain stays public while previews remain protected (see [deployment troubleshooting](../DEPLOYMENT.md#vercel-deployment-protection-troubleshooting)).

1. Open the app and point out the backend health indicator.
2. Show the existing `Java` tag.
3. Open the `Java Backend Revision` sample note and explain that it is linked to the Java tag.
4. Search for `dependency injection`. Explain that the search checks note content as well as titles.
5. Explain that the data remains after refreshing because it is stored in the hosted relational database, not only in browser memory.

The app is currently a **shared public demo**. Do not create personal or confidential notes during an interview. Avoid deleting shared records in front of an interviewer.

## 7. Testing and CI

- Backend tests run with the Spring Boot test stack and H2 in test scope, so the automated test suite does not need the hosted TiDB instance.
- GitHub Actions runs backend tests and a frontend production build.
- The production smoke test verified the health indicator, tag creation, note creation with tag association, persistence after refresh, and content search.
- The backend suite covers the note and tag API workflows, including updates and deletion. The browser smoke test did not separately exercise the edit and delete buttons.

CI workflow: https://github.com/jugrajsingh08/second-brain/actions/workflows/ci.yml

## 8. Questions you should be able to answer

**Why did you use Spring Boot?**

It provides a structured way to build Java REST APIs, dependency injection, configuration, validation integration, and easy integration with Spring Data JPA.

**What is the difference between a controller and a service?**

The controller maps HTTP requests and responses. The service contains application rules and coordinates repository operations.

**What does JPA do, and what does Hibernate do?**

JPA defines the persistence API and mapping model. Hibernate is the ORM implementation used here to map Java entities to database tables and execute persistence operations.

**Why use a many-to-many relationship?**

A note can have several tags, and the same tag can be reused by many notes. A join table stores those links.

**How does content search work?**

The search endpoint passes the keyword to a Spring Data JPA query that checks both the title and content, ignoring case.

**Why use pagination?**

It limits each response to a requested page, reducing the amount of data transferred and processed at once.

**How is the backend URL different between local and production?**

Locally, Vite proxies `/api` to Spring Boot. In production, `VITE_API_BASE_URL` points directly to the Render service.

**How did you deploy the backend?**

Render builds the Java application from the repository's Dockerfile and starts the packaged JAR. Render supplies the port; database connection details are configured as environment variables.

**How did you connect the hosted database?**

The backend uses the MySQL JDBC driver and a TLS-enabled JDBC URL to connect to TiDB Cloud. The generated TiDB username must be copied in full.

**What would you improve next?**

Add authentication and per-user data ownership before supporting multiple real users. Then add database migrations, stronger integration tests against a production-like database, and more detailed monitoring.

## 9. Limitations — answer honestly

- There is no authentication, authorization, or per-user workspace isolation.
- The public demo is shared; visitors can modify its records.
- The database schema is currently managed by Hibernate using the configured DDL mode; a migration tool is not included.
- The live browser smoke test covered create, tag association, refresh persistence, and search. Edit and delete are implemented and covered by backend tests, but were not part of that browser smoke test.

Being clear about limitations is better than claiming features that are not implemented.

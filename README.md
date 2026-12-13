# Second Brain

[![CI](https://github.com/jugrajsingh08/second-brain/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/jugrajsingh08/second-brain/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-20232A?logo=react&logoColor=61DAFB)

![Second Brain Hero](docs/hero.svg)

**A full-stack personal knowledge management app for capturing, organizing, and finding notes.** The React interface talks to a Java 17 / Spring Boot REST API, which persists notes and tags in a MySQL-compatible database.

<p align="center">
  <a href="https://second-brain-uday-e0e2.vercel.app"><strong>🚀 Open Live Demo</strong></a>
  &nbsp; · &nbsp;
  <a href="https://second-brain-87gv.onrender.com/health">Backend Health</a>
  &nbsp; · &nbsp;
  <a href="https://github.com/jugrajsingh08/second-brain">Source Code</a>
</p>

> **Live demo note:** The hosted production demo is read-only. Visitors can browse notes, search by title or content, sort, paginate, and view tags. Create, update, and delete requests are blocked by the backend. The demo has no user accounts or private workspaces, so do not enter personal or confidential information.

## Live Demo

| Part | URL | What it does |
| --- | --- | --- |
| Frontend | [second-brain-uday-e0e2.vercel.app](https://second-brain-uday-e0e2.vercel.app) | React + Vite web application |
| Backend health | [second-brain-87gv.onrender.com/health](https://second-brain-87gv.onrender.com/health) | Spring Boot health response |
| API | [second-brain-87gv.onrender.com](https://second-brain-87gv.onrender.com) | Notes and tags REST endpoints |

**Public production smoke test (2026-12-13):** `GET /health` reports `RUNNING · v1.0.0`; `GET /tags` returns the sample `Java` tag; `GET /notes?page=0&size=6&sort=id,desc` returns the `Java Backend Revision` note with its associated tag; and `GET /notes/search?keyword=dependency` finds that note. These are read-only production checks. Create, update, and delete workflows are intentionally disabled on the shared hosted demo and remain available for local development and automated tests.

**Demo record currently available:** the `Java` tag and a note titled `Java Backend Revision`. The note demonstrates tag association, persistence, and searching for the phrase `dependency injection`.

## Features

- **Notes CRUD** — create, list, update, and delete notes.
- **Tags** — create tags and associate multiple tags with a note.
- **Content search** — case-insensitive search across note titles and content.
- **Pagination and sorting** — server-side pagination with configurable sort order.
- **Validation and error handling** — request validation, duplicate/unknown-tag checks, and centralized exception handling.
- **Backend health check** — `GET /health` reports application status and version.
- **CI checks** — GitHub Actions runs backend tests and a frontend production build.

## Architecture

![Architecture](docs/architecture.svg)

The repository also includes a project hero graphic at [docs/hero.svg](docs/hero.svg). The live demo is the best way to see the current interface and interact with the application.

For interview preparation, see the [implementation-based Interview Guide](docs/INTERVIEW_GUIDE.md), covering architecture, data modeling, API design, testing, deployment, and limitations.

1. **React + Vite** renders the interface and sends HTTP requests through the API client.
2. **Spring MVC controllers** expose REST endpoints for notes, tags, and health.
3. **Service classes** implement note/tag workflows and resolve tag IDs into database entities.
4. **Spring Data JPA + Hibernate** map Java entities to relational tables.
5. **MySQL-compatible TiDB** stores notes, tags, and the many-to-many association.
6. **Vercel and Render** host the frontend and Dockerized backend separately.

### Data model

- A `Note` stores a title and content.
- A `Tag` stores a name.
- Notes and tags have a **many-to-many** relationship, represented through the `note_tags` join table.
- The API accepts tag IDs when creating or updating a note; the service resolves and validates those IDs before saving.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Frontend | React 19, Vite, JavaScript, CSS |
| Backend | Java 17, Spring Boot 3.5, Spring MVC |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL-compatible TiDB Cloud |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring Boot Test, H2 (test scope) |
| Build and deployment | Maven Wrapper, Docker, GitHub Actions, Vercel, Render |

## API Endpoints

Base URL: `https://second-brain-87gv.onrender.com`

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | `/health` | Health and version response |
| GET | `/notes?page=0&size=6&sort=id,desc` | List notes with pagination and sorting |
| POST | `/notes` | Create a note (local development; blocked on the hosted read-only demo) |
| PUT | `/notes/{id}` | Update a note (local development; blocked on the hosted read-only demo) |
| DELETE | `/notes/{id}` | Delete a note (local development; blocked on the hosted read-only demo) |
| GET | `/notes/search?keyword=...` | Case-insensitive search across title and content |
| GET | `/tags` | List tags |
| POST | `/tags` | Create a tag (local development; blocked on the hosted read-only demo) |

## Run Locally

### Prerequisites

- Java 17 or later
- Node.js 22 or later
- MySQL running locally

### 1. Clone the repository

```bash
git clone https://github.com/jugrajsingh08/second-brain.git
cd second-brain
```

### 2. Create the database

```sql
CREATE DATABASE second_brain;
```

The backend defaults to username `root` and an empty password. Set local environment variables if your MySQL setup uses different credentials. To enable note/tag writes during local development, set `DEMO_READ_ONLY=false`; the default is read-only.

**Windows PowerShell**

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-local-password"
$env:DEMO_READ_ONLY="false"
```

**macOS / Linux**

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-local-password
export DEMO_READ_ONLY=false
```

Never commit real database credentials to Git.

### 3. Run the backend

From the repository root:

**Windows**

```powershell
cd second-brain
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
cd second-brain
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. Check `http://localhost:8080/health`.

### 4. Run the frontend

Open a second terminal at the repository root:

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. During local development, the Vite proxy forwards `/api/*` to the local Spring Boot backend.

## Tests and Continuous Integration

Run backend tests (the test profile uses H2 and does not require a local MySQL server):

```bash
cd second-brain
./mvnw test
```

The backend test suite covers health and application startup, note/tag workflows, validation, search, pagination, associations, updates, and deletion.

Check the frontend production build:

```bash
cd frontend
npm ci
npm run build
```

GitHub Actions runs both backend tests and the frontend build on pushes to `main` and `jugraj-*` branches, and on pull requests targeting `main`.

## Deployment

The live project uses:

- **Vercel** for the React frontend (`frontend` root directory).
- **Render** for the Spring Boot Docker web service (`second-brain` root directory).
- **TiDB Cloud** for MySQL-compatible persistent storage.

See [DEPLOYMENT.md](DEPLOYMENT.md) for environment variables, CORS configuration, and deployment steps.

## Current Scope and Limitations

- **Read-only public demo:** the production UI hides editing controls, and the backend rejects write methods. The existing sample notes and tags remain visible to every visitor.
- **No authentication or user authorization:** this is one shared demo workspace, not a private multi-user notes service.
- **Demo data only:** do not store private, confidential, or sensitive information.
- **Free hosting behavior:** the Render free web service may spin down after inactivity, so the first request can be slower while it wakes.
- **External database:** persistent data is stored in TiDB, not on the Render container filesystem.
- **Not implemented:** per-user workspaces, authentication, role-based access, and database migration tooling.

## Technical Documentation

See [docs/PROJECT_WALKTHROUGH.md](docs/PROJECT_WALKTHROUGH.md) for the implementation overview, architecture and request flow, data model, API behavior, deployment configuration, testing approach, and current scope.

## Author

**Jugraj Singh** · [GitHub](https://github.com/jugrajsingh08) · [LinkedIn](https://www.linkedin.com/in/jugrajsingh08/)

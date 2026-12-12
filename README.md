# Second Brain

![Second Brain Hero](docs/hero.svg)

A full-stack personal knowledge management application. Create, organize, search, and manage notes with tags, powered by a React frontend and a Java Spring Boot backend backed by MySQL-compatible storage.

## Features

- **Notes CRUD** — create, view, update, and delete notes
- **Tags** — create tags, save them in the database, and associate them with notes
- **Search** — case-insensitive search across note titles and content
- **Sorting & Pagination** — configurable page size and sort order
- **Validation** — request validation, unknown-tag checks, duplicate-tag checks, and centralized exception handling
- **Health Endpoint** — backend health check at `/health`

## Architecture

![Architecture](docs/architecture.svg)

1. React UI runs as a Vite application
2. Vite proxies `/api` requests to Spring Boot during local development
3. Spring MVC controllers receive note and tag requests
4. Service classes implement the application rules
5. Spring Data JPA / Hibernate maps entities to relational tables
6. MySQL stores notes, tags, and their many-to-many relationship

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 19, Vite, JavaScript, CSS |
| Backend | Java 17, Spring Boot 3.5, Spring MVC, Spring Data JPA, Hibernate |
| Database | MySQL (MySQL-compatible TiDB Cloud Starter can be used for a free hosted demo) |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring Boot Test, H2 in-memory database |
| Build & deploy | Maven Wrapper, Docker, Vercel, Render |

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

The backend defaults to username `root` and an empty password. Set your local environment variables if your MySQL setup uses different credentials:

**Windows PowerShell**

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-local-password"
```

**macOS / Linux**

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-local-password
```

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

Open `http://localhost:5173`. When `VITE_API_BASE_URL` is unset, Vite proxies `/api/*` to the local Spring Boot backend.

## API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/health` | Health check |
| GET | `/notes?page=0&size=6&sort=id,desc` | List notes with pagination and sorting |
| POST | `/notes` | Create a note |
| PUT | `/notes/{id}` | Update a note |
| DELETE | `/notes/{id}` | Delete a note |
| GET | `/notes/search?keyword=...` | Search note titles and content (case-insensitive) |
| GET | `/tags` | List all tags |
| POST | `/tags` | Create a tag |

## Tests

Run the backend test suite (it uses an in-memory H2 database and does not require a local MySQL server):

```bash
cd second-brain
./mvnw test
```

The tests cover application startup, health responses, CORS preflight behavior, note creation and retrieval, tag associations, search, pagination, validation, duplicate tags, note updates, tag removal, deletion, and missing-note responses.

The frontend production build can be checked with:

```bash
cd frontend
npm ci
npm run build
```

GitHub Actions runs the backend tests and frontend build on pushes to `main` and `jugraj-*` branches, and on pull requests targeting `main`.

## Deployment

Deployment instructions for a Render Docker backend and Vercel frontend are in [DEPLOYMENT.md](DEPLOYMENT.md).

## Current Scope and Limitations

- No user authentication or authorization is implemented. The deployed demo is shared: anyone with its public URL can create, update, or delete notes. Do not enter private or sensitive information.
- The free Render web service can spin down after inactivity, so the first request may be delayed while it starts.
- The demo requires an external MySQL-compatible database; the free Render filesystem is not used for database storage.
- Swagger / OpenAPI documentation and database migration tooling are not included.

## Author

**Jugraj Singh** — [GitHub](https://github.com/jugrajsingh08)

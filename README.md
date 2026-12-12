# Second Brain

![Second Brain Hero](docs/hero.svg)

A full-stack personal knowledge management application. Create, organize, search, and manage notes with tags using a React frontend and a Java Spring Boot backend backed by MySQL.

## Features

- **Notes CRUD** — create, view, update, and delete notes
- **Tags** — create tags, load existing tags, and associate them with notes
- **Search** — search notes by title keyword
- **Sorting and pagination** — configurable page size and sort order
- **Validation** — request validation with centralized exception handling
- **Health endpoint** — backend status endpoint for local and hosted environments

## Architecture

![Architecture](docs/architecture.svg)

1. React UI runs on Vite (port 5173).
2. In development, Vite proxies `/api/*` requests to Spring Boot (port 8080) and removes the `/api` prefix.
3. Spring MVC controllers receive the HTTP requests.
4. Service classes handle note and tag operations.
5. Spring Data JPA / Hibernate maps Java entities to MySQL tables.
6. MySQL stores notes, tags, and their many-to-many relationship.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 19, Vite, JavaScript, CSS |
| Backend | Java 17, Spring Boot 3.5, Spring MVC, Spring Data JPA, Hibernate |
| Database | MySQL |
| Testing | JUnit 5, Spring Boot Test, TestRestTemplate, H2 |
| Build and deployment | Maven Wrapper, Docker, Vercel, Render |

## Run locally

### Prerequisites

- Java 17 or later
- Node.js 22.12+ (or 20.19+) and npm
- MySQL 8.x

### 1. Clone the repository

```bash
git clone https://github.com/jugrajsingh08/second-brain.git
cd second-brain
```

### 2. Create the database

In MySQL, run:

```sql
CREATE DATABASE second_brain;
```

Configure the database username and password through environment variables. The default JDBC URL is `jdbc:mysql://localhost:3306/second_brain`; set `DB_URL` only when using a different connection URL.

**Windows PowerShell:**

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
cd second-brain
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
cd second-brain
DB_USERNAME=root DB_PASSWORD=your-local-mysql-password ./mvnw spring-boot:run
```

The backend starts at `http://localhost:8080`.

### 3. Run the frontend

In a second terminal, from the repository root:

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. Leave `VITE_API_BASE_URL` unset for local development; the Vite proxy forwards API requests to the backend.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/` or `/health` | Backend health check |
| GET | `/notes?page=0&size=6&sort=id,desc` | List notes with pagination and sorting |
| POST | `/notes` | Create a note |
| PUT | `/notes/{id}` | Update a note |
| DELETE | `/notes/{id}` | Delete a note |
| GET | `/notes/search?keyword=...` | Search notes by title |
| GET | `/tags` | List tags |
| POST | `/tags` | Create a tag |

## Tests and builds

Backend tests use an in-memory H2 database, so a local MySQL server is not required for tests:

```bash
cd second-brain
./mvnw test
```

On Windows, use `.\mvnw.cmd test`.

Build the frontend:

```bash
cd frontend
npm ci
npm run build
```

GitHub Actions runs the backend tests and frontend production build on pushes and pull requests.

## Deployment

The repository includes deployment configuration and a step-by-step guide for a Vercel frontend, Render Docker backend, and MySQL database.

See [DEPLOYMENT.md](DEPLOYMENT.md) before deploying. The backend needs a reachable MySQL database and the frontend origin must be listed in `CORS_ALLOWED_ORIGINS`.

## Security and current scope

- Authentication and authorization are **not implemented**.
- The API allows create, update, and delete operations without signing in.
- Do not store personal, confidential, or sensitive notes in a publicly accessible deployment. Use sample/demo data until authentication and authorization are added.
- Swagger/OpenAPI documentation and database migrations are not currently included.

## Repository structure

```text
second-brain/
├── frontend/          # React + Vite application
├── second-brain/      # Spring Boot backend and Maven wrapper
├── docs/              # Architecture and hero assets
├── DEPLOYMENT.md      # Vercel / Render deployment guide
└── README.md
```

## Author

**Jugraj Singh** — [GitHub](https://github.com/jugrajsingh08)

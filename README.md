# Second Brain

![Second Brain Hero](docs/hero.svg)

A full-stack personal knowledge management application. Create, organize, search, and manage notes with tags, powered by a React frontend and a Java Spring Boot backend backed by MySQL.

## Current Features

- **Notes CRUD** — create, view, update, and delete notes
- **Tags** — create tags and associate them with notes
- **Search** — search notes by title keyword
- **Sorting & Pagination** — configurable page size and sort order
- **Validation** — input validation with centralized exception handling
- **Health Endpoint** — backend health check

## Architecture

![Architecture](docs/architecture.svg)

1. React UI running on Vite dev server (port 5173)
2. Vite proxies `/api` requests to the Spring Boot backend (port 8080)
3. Spring Boot controllers receive requests via Spring MVC
4. Service layer handles business logic
5. Spring Data JPA / Hibernate maps entities to MySQL
6. MySQL stores notes and tags in the `second_brain` database

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 19, Vite, JavaScript, CSS |
| Backend | Java 17, Spring Boot 3.5, Spring MVC, Spring Data JPA, Hibernate |
| Database | MySQL |
| Build | Maven (wrapper included) |

## Prerequisites

- Java 17 or later
- Node.js and npm
- MySQL running locally

## Setup

### 1. Clone

```bash
git clone https://github.com/jugrajsingh08/second-brain.git
cd second-brain
```

### 2. Configure Database

Start MySQL and create the database:

```sql
CREATE DATABASE second_brain;
```

Set environment variables:

- `DB_USERNAME` — defaults to `root`
- `DB_PASSWORD` — your MySQL password

> **Reminder:** Never commit credentials to the repository. Use environment variables or a `.env` file excluded by `.gitignore`.

### 3. Run Backend

```bash
# Windows
cd second-brain
.\mvnw.cmd spring-boot:run

# Unix / macOS
cd second-brain
./mvnw spring-boot:run
```

Backend runs at `http://localhost:8080`.

### 4. Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

## API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/` | Health check |
| GET | `/notes?page=0&size=6&sort=id,desc` | List notes with pagination |
| POST | `/notes` | Create a note |
| PUT | `/notes/{id}` | Update a note |
| DELETE | `/notes/{id}` | Delete a note |
| GET | `/notes/search?keyword=...` | Search notes by title |
| GET | `/tags` | List all tags |
| POST | `/tags` | Create a tag |

## Repository Structure

```
second-brain/
├── frontend/          # React + Vite frontend
├── second-brain/      # Spring Boot backend
├── docs/              # Documentation assets
├── .gitignore
└── README.md
```

## Limitations

- No user authentication or authorization yet
- No production deployment or Docker setup
- Backend test source folder is currently empty
- No Swagger/OpenAPI documentation yet

## Planned Next Steps

*Not yet implemented — listed for reference.*

- User authentication with Spring Security and JWT
- Docker-based deployment
- API documentation with Swagger / OpenAPI
- Cloud hosting

## Author

**Jugraj Singh** — [GitHub](https://github.com/jugrajsingh08)

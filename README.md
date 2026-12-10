# Second Brain 🧠

### Your Personal Knowledge Management System

Second Brain is a full-stack knowledge management application built to help users create, organize, search, and manage personal notes efficiently.

It combines a React frontend with a Java Spring Boot backend and MySQL database, providing a structured way to manage knowledge through notes, tags, and search functionality.

## Features

- Create, view, update, and delete notes.
- Organize notes using tags.
- View and create tags.
- Search notes.
- Sort and paginate notes.
- Input validation and centralized exception handling.
- REST API integration between frontend and backend.

## Tech Stack

**Frontend**
- React
- JavaScript
- Vite
- CSS

**Backend**
- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Maven

**Database**
- MySQL

**Tools**
- Git
- GitHub
- IntelliJ IDEA
- Postman / HTTP Client

## Project Structure

```text
second-brain/
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── assets/
│   │   ├── App.jsx
│   │   ├── api.js
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── second-brain/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
└── README.md
```

## Getting Started

### Prerequisites

- Java 17 or later
- Node.js and npm
- MySQL
- Git

### 1. Clone the repository

```bash
git clone https://github.com/jugraj-008/second-brain.git
cd second-brain
```

### 2. Configure the database

Start MySQL and create the database:

```sql
CREATE DATABASE second_brain;
```

The backend uses these environment variables:

- `DB_USERNAME` — defaults to `root`
- `DB_PASSWORD` — your MySQL password

Configure them in PowerShell before starting the backend:

```powershell
$env:DB_USERNAME = "root"
$secure = Read-Host "Enter MySQL password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
```

### 3. Run the backend

Open a terminal in the project root:

```powershell
cd second-brain
.\mvnw.cmd spring-boot:run
```

Backend runs at:

`http://localhost:8080`

### 4. Run the frontend

Open another terminal in the project root:

```powershell
cd frontend
npm install
npm run dev
```

Frontend runs at:

`http://localhost:5173`

The Vite development server proxies `/api` requests to the backend.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/tags` | Retrieve tags |
| POST | `/tags` | Create a tag |

The backend also provides note management endpoints.

## Future Enhancements

- User authentication and authorization using Spring Security and JWT.
- Improved note organization and tag filtering.
- Docker-based deployment.
- API documentation using Swagger / OpenAPI.
- Cloud deployment.

## Author

**Jugraj Singh**

GitHub: [@jugraj-008](https://github.com/jugraj-008)

---

Built with Java, Spring Boot, React, and MySQL.

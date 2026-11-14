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

The API runs at http://localhost:8080.
Sample requests are in requests.http.

## Verification
Creation, title search, updating, and deletion were checked against
a local MySQL database.

## Current scope
Backend API only. Authentication and a frontend are not implemented.

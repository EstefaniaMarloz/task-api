# Task API

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-black?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)

A production-ready REST API for task management, built with Spring Boot 3 and Java 21. It demonstrates stateless JWT authentication, role-based access control (RBAC), full CRUD operations, global error handling, and containerized deployment — all structured following clean architecture principles.

---

## Table of Contents

- [Problem it solves](#problem-it-solves)
- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [API reference](#api-reference)
- [Running locally](#running-locally)
- [Environment variables](#environment-variables)
- [Deploying to Railway](#deploying-to-railway)
- [Live Swagger UI](#live-swagger-ui)
- [Contact](#contact)

---

## Problem it solves

Teams and individuals often need a lightweight backend to track tasks without reaching for a full project-management suite. This API provides:

- Secure multi-user task management — each user owns their data
- Admin oversight — promote users, audit all tasks, remove accounts
- A clean, documented contract ready to back any frontend (React, mobile, CLI)

---

## Architecture

```
┌────────────────────────────────────────────────────────────┐
│                        HTTP Client                         │
└────────────────────────┬───────────────────────────────────┘
                         │ HTTPS
┌────────────────────────▼───────────────────────────────────┐
│                   Spring Boot 3 App                        │
│                                                            │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Spring Security Filter Chain            │  │
│  │   JwtAuthenticationFilter → SecurityContextHolder   │  │
│  └──────────────────────────┬───────────────────────────┘  │
│                             │                              │
│  ┌──────────────────────────▼───────────────────────────┐  │
│  │                     Controllers                      │  │
│  │   AuthController  TaskController  UserController    │  │
│  └──────────────────────────┬───────────────────────────┘  │
│                             │                              │
│  ┌──────────────────────────▼───────────────────────────┐  │
│  │                      Services                        │  │
│  │      AuthService    TaskService    UserService       │  │
│  └──────────────────────────┬───────────────────────────┘  │
│                             │                              │
│  ┌──────────────────────────▼───────────────────────────┐  │
│  │               Repositories (Spring Data JPA)         │  │
│  └──────────────────────────┬───────────────────────────┘  │
└────────────────────────────┬───────────────────────────────┘
                             │
              ┌──────────────▼──────────────┐
              │       PostgreSQL 16          │
              │   users  |  tasks           │
              └──────────────────────────────┘
```

### Package structure

```
com.estefania.taskapi
├── config/          SecurityConfig, OpenApiConfig
├── controller/      AuthController, TaskController, UserController
├── dto/
│   ├── request/     LoginRequest, RegisterRequest, TaskRequest, RoleUpdateRequest
│   └── response/    AuthResponse, TaskResponse, UserResponse, ErrorResponse
├── entity/          User, Task
├── enums/           Role, TaskStatus, TaskPriority
├── exception/       GlobalExceptionHandler, ResourceNotFoundException, TaskNotOwnedException
├── repository/      UserRepository, TaskRepository
├── security/        JwtService, JwtAuthenticationFilter, UserDetailsServiceImpl
└── service/         AuthService, TaskService, UserService
```

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 (Virtual Threads ready) |
| Framework | Spring Boot 3.2 |
| Security | Spring Security 6 + JJWT 0.12 |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL 16 |
| Validation | Jakarta Bean Validation |
| Documentation | SpringDoc OpenAPI 3 / Swagger UI |
| Build | Maven 3.9 |
| Container | Docker (multi-stage, Alpine JRE) |
| Deployment | Railway |

---

## API reference

All endpoints are fully documented in the live Swagger UI. Below are the most common operations.

### Authentication

#### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "jane",
  "email": "jane@example.com",
  "password": "secret123"
}
```

Response `201 Created`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "jane",
  "role": "USER"
}
```

#### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "jane",
  "password": "secret123"
}
```

Response `200 OK`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "jane",
  "role": "USER"
}
```

---

### Tasks (requires `Authorization: Bearer <token>`)

#### Create a task

```http
POST /api/tasks
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Write unit tests",
  "description": "Cover service layer with JUnit 5",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "2025-06-30"
}
```

Response `201 Created`:
```json
{
  "id": 1,
  "title": "Write unit tests",
  "description": "Cover service layer with JUnit 5",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "2025-06-30",
  "owner": "jane",
  "createdAt": "2025-05-09T10:00:00",
  "updatedAt": "2025-05-09T10:00:00"
}
```

#### List tasks

```http
GET /api/tasks
Authorization: Bearer <token>
```

> Users see only their tasks. ADMIN users see all tasks.

#### Update a task

```http
PUT /api/tasks/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Write unit tests",
  "status": "IN_PROGRESS",
  "priority": "HIGH"
}
```

#### Delete a task

```http
DELETE /api/tasks/1
Authorization: Bearer <token>
```

Response `204 No Content`.

---

### User management (ADMIN only)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get user by ID |
| `PATCH` | `/api/users/{id}/role` | Change user role |
| `DELETE` | `/api/users/{id}` | Delete user |

#### Change user role

```http
PATCH /api/users/2/role
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "role": "ADMIN"
}
```

---

### Error format

All errors follow a consistent shape:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Task not found with id: 99",
  "timestamp": "2025-05-09T10:05:00"
}
```

| Status | Scenario |
|---|---|
| `400` | Bean Validation failure |
| `401` | Invalid or missing JWT |
| `403` | Accessing another user's resource |
| `404` | Entity not found |
| `409` | Username or email conflict |
| `500` | Unexpected server error |

---

### Available enum values

| Enum | Values |
|---|---|
| `TaskStatus` | `PENDING`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| `TaskPriority` | `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` |
| `Role` | `USER`, `ADMIN` |

---

## Running locally

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker (optional — for PostgreSQL)

### 1. Clone the repository

```bash
git clone https://github.com/EstefaniaMarloz/task-api.git
cd task-api
```

### 2. Start PostgreSQL

Using Docker:
```bash
docker run -d \
  --name taskdb \
  -e POSTGRES_DB=taskdb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine
```

### 3. Configure environment variables (optional)

The application ships with sane defaults for local development. To override:

```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/taskdb
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres
export JWT_SECRET=your-256-bit-base64-secret
export JWT_EXPIRATION=86400000
```

### 4. Build and run

```bash
mvn spring-boot:run
```

The API is available at `http://localhost:8080`.
Swagger UI is at `http://localhost:8080/swagger-ui.html`.

### 5. Run with Docker Compose (alternative)

```yaml
# docker-compose.yml
services:
  db:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: taskdb
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"

  api:
    build: .
    ports:
      - "8080:8080"
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/taskdb
      DATABASE_USERNAME: postgres
      DATABASE_PASSWORD: postgres
      JWT_SECRET: 404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
    depends_on:
      - db
```

```bash
docker compose up --build
```

---

## Environment variables

| Variable | Default | Description |
|---|---|---|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/taskdb` | JDBC connection URL |
| `DATABASE_USERNAME` | `postgres` | Database user |
| `DATABASE_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | *(see application.yml)* | Base64-encoded 256-bit HMAC secret |
| `JWT_EXPIRATION` | `86400000` | Token lifetime in milliseconds (24 h) |
| `PORT` | `8080` | HTTP server port (set automatically by Railway) |

---

## Deploying to Railway

1. Fork or push this repo to GitHub.
2. Create a new project on [Railway](https://railway.app) and add:
   - A **PostgreSQL** plugin — Railway injects `DATABASE_URL` automatically.
   - A **GitHub repo** deployment pointing to this repo.
3. Add the following env vars in Railway's dashboard:
   ```
   JWT_SECRET=<generate a 32-byte base64 string>
   ```
4. Railway detects the `Dockerfile` and builds automatically on every push to `main`.

---

## Live Swagger UI

> **Link coming soon** — will be added after production deployment.

---

## GitHub Repository

[https://github.com/EstefaniaMarloz/task-api](https://github.com/EstefaniaMarloz/task-api)

---

## Contact

**Francisca Estefania Martinez Lozano**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/estefaniaml)
[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/EstefaniaMarloz)

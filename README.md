# Taskly

A task management REST API built with Java and Spring Boot, backed by PostgreSQL.

> **Status: in progress.** Creating, fetching and listing tasks (with filtering and paging) are done and tested. Updating, deleting and user accounts are planned. See the [roadmap](#roadmap).

## Features

- Create a task with a title, an optional description, an optional due date and a status (`TODO`, `DOING`, `DONE`; defaults to `TODO`)
- Fetch a single task by id
- List tasks with an optional status filter and paging, newest first
- Request validation: a blank or missing title is rejected with `400`
- A clear `404` when a task does not exist
- Database schema managed with versioned Flyway migrations

## Tech stack

| Area | Choice |
|---|---|
| Language / build | Java, Maven |
| Framework | Spring Boot 4 (Spring Web, Spring Data JPA, Bean Validation) |
| Database | PostgreSQL 17 |
| Migrations | Flyway |
| Tests | JUnit 5, Spring `MockMvcTester`, Testcontainers (real PostgreSQL) |
| Local development | Docker Compose (started automatically by Spring Boot) |

## Running it locally

You need a JDK and Docker Desktop (it must be running).

```bash
git clone https://github.com/hssame19/taskly.git
cd taskly
./mvnw spring-boot:run
```

Spring Boot's Docker Compose support reads `compose.yaml` and starts a local PostgreSQL for you. Flyway creates the tables on startup. The API is then available at `http://localhost:8080`.

Try it:

```bash
# create a task
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy milk","description":"non dairy","dueDate":"2027-01-15","status":"TODO"}'

# fetch it (use the id from the response)
curl http://localhost:8080/tasks/<id>

# list the first page of TODO tasks
curl "http://localhost:8080/tasks?status=TODO&page=0&size=10"
```

## Running the tests

```bash
./mvnw test
```

Docker must be running. The integration tests start a throwaway PostgreSQL 17 container with Testcontainers, so they run against the same database engine as production, not an in-memory substitute. The schema is built by the real Flyway migrations.

## API

### `POST /tasks`

Creates a task.

| Field | Type | Required | Notes |
|---|---|---|---|
| `title` | string | yes | must not be blank |
| `description` | string | no | |
| `dueDate` | string (`yyyy-MM-dd`) | no | |
| `status` | `TODO` \| `DOING` \| `DONE` | no | defaults to `TODO` |

Returns `201 Created` with the saved task, including its generated `id`.

### `GET /tasks/{id}`

Returns the task, or `404 Not Found` if it does not exist.

### `GET /tasks`

Returns a page of tasks, newest first.

| Query parameter | Default | Meaning |
|---|---|---|
| `status` | none (all tasks) | only tasks with this status |
| `page` | `0` | zero-based page number |
| `size` | `20` | tasks per page |

The response uses a fixed paging layout:

```json
{
  "content": [
    { "id": "…", "title": "Walk the dog", "description": "…", "dueDate": "2027-01-15", "status": "TODO" }
  ],
  "page": { "size": 20, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```

### Errors

| Status | When |
|---|---|
| `400 Bad Request` | blank or missing title, malformed JSON, unknown status value |
| `404 Not Found` | no task with the given id |

## Design decisions

- **Layers:** controller → service → repository. Controllers translate HTTP, the service holds the rules (for example, applying the default status), and the repository handles persistence.
- **DTOs separate from entities:** the JSON the API exposes is independent of the database mapping, so either can change without breaking the other.
- **Stable paging contract:** list responses use Spring Data's `PagedModel` with a fixed JSON layout, and not a serialized `Page`, whose structure is not guaranteed.
- **Schema under version control:** Flyway migrations (`V1` creates the table, `V2` adds description, status and due date). Applied migrations are never edited, and Hibernate only validates the schema (`ddl-auto=validate`).
- **Enums stored as text:** the status is stored as a string, so reordering the enum can never change the meaning of existing rows.
- **Tests against real PostgreSQL:** integration tests use Testcontainers instead of H2, so constraints, types and migrations behave as they do in production. The project was developed test-first.

## Project structure

```
src/main/java/com/hssame19/taskly/
├── controller/    REST endpoints, request/response records, exception handling
├── service/       business logic
├── domain/        shared types such as TaskStatus
└── persistence/   JPA entity and repository
src/main/resources/db/migration/   Flyway migrations
```

## Roadmap

- [x] Create, fetch and list tasks
- [x] Validation and error responses
- [x] Paging, status filter and sorting
- [x] Flyway migrations and Testcontainers integration tests
- [ ] Limits on `page` and `size`
- [ ] Update (`PUT /tasks/{id}`) and delete (`DELETE /tasks/{id}`)
- [ ] User accounts and authentication, with each user seeing only their own tasks
- [ ] Web front end and deployment
- [ ] Notes and a calendar

## Limitations

- No authentication yet: every task is visible to every caller.
- No update or delete endpoints yet.
- No upper limit on `size` yet.
- Not deployed.

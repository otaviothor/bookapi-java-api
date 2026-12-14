# Social Reading Tracker

A backend-first social reading app for keeping track of books and sharing reading activity with friends. Users will be able to save books they want to read, are reading, or have read; connect with friends; and share reviews and comments. The project is inspired by social reading communities, while defining its own product and identity.

The backend includes JWT-based reader registration/login, PostgreSQL persistence, and Flyway migrations for users, books, personal shelves, friendships, comments, and reviews. Book, shelf, friendship, and review APIs are still planned.

## Technology

- Java 21
- Spring Boot and Maven
- Spring Web MVC, Spring Data JPA, and Jakarta Validation
- PostgreSQL
- Spring Security with JWT bearer tokens
- Springdoc OpenAPI
- Docker Compose for the PostgreSQL development service

## Run locally

Prerequisites: Java 21, Docker with the Compose plugin, and a running Docker daemon.

1. Start PostgreSQL and pgweb with Compose:

   ```bash
   docker compose up -d db pgweb
   ```

2. Start the API from the repository root:

   ```bash
   ./mvnw spring-boot:run
   ```

You can also manage the Compose services individually: `docker compose up -d db` starts PostgreSQL, and `docker compose up -d pgweb` starts pgweb (and its PostgreSQL dependency). The API runs locally with Maven, not in Compose.

The API uses the default local database settings from `application.yaml` (`bookapi` on `localhost:5432`, user `postgres`). Flyway applies migrations from `src/main/resources/db/migration`. For a database that already contains the schema from the former `db/init/01_schema.sql`, Flyway baselines it at version 1 and applies subsequent migrations, preserving existing records. Back up the database before starting the application with migrations enabled. Do not remove the Compose volume to update the schema.

Check application health at <http://localhost:8080/actuator/health>. OpenAPI UI is available at <http://localhost:8080/swagger-ui/index.html>; as API endpoints are added, they will appear there.
When started with Docker Compose, pgweb is available at <http://localhost:8081> and connects to the `bookapi` database.

To stop the database service:

```bash
docker compose down
```

The named PostgreSQL volume is preserved by this command.

## Configuration

The application reads database settings from `POSTGRES_URL`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`. For example, to use a non-default local database:

```bash
POSTGRES_URL=jdbc:postgresql://localhost:5432/bookapi \
POSTGRES_USER=postgres \
POSTGRES_PASSWORD=your-local-password \
JWT_SECRET="$(openssl rand -base64 32)" \
./mvnw spring-boot:run
```

`JWT_SECRET` is required and must be at least 32 bytes; `JWT_EXPIRATION` optionally sets the token lifetime as an ISO-8601 duration (default `PT1H`). The Compose file only runs PostgreSQL and pgweb; export these variables in the same shell before starting the API.

## Authentication

Register with `POST /api/auth/register` using `{"name":"Reader","email":"reader@example.com","password":"at-least-8-characters"}`. Login at `POST /api/auth/login` with email and password. Both return a bearer token and a safe user object; passwords are BCrypt-hashed and never returned. Use the token with `GET /api/users/me`:

```bash
curl -H "Authorization: Bearer $ACCESS_TOKEN" http://localhost:8080/api/users/me
```

Update the authenticated reader's display name with `PATCH /api/users/me`:

```bash
curl -X PATCH http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <access-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Updated Reader"}'
```

Change the authenticated reader's password by providing the current and new passwords:

```bash
curl -X PATCH http://localhost:8080/api/users/me/password \
  -H "Authorization: Bearer <access-token>" \
  -H "Content-Type: application/json" \
  -d '{"currentPassword":"current-password","newPassword":"new-password"}'
```

The new password must be between 8 and 72 characters. The endpoint returns `204 No Content` when the password is changed.

Registration and login are public. Other API routes require a valid bearer token. Hibernate validates the schema managed by Flyway; it does not modify the database schema automatically.

## Project plan

See [REQUIREMENTS.md](REQUIREMENTS.md) for the phased implementation plan, planned user workflows, and definition of done.

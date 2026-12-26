# Social Reading Tracker

A social reading app for managing a personal book shelf, connecting with friends, and sharing ratings and reviews. It uses Java 21, Spring Boot, PostgreSQL, JWT bearer authentication, Flyway migrations, and a small dependency-free browser client.

## Architecture

- Controllers map HTTP requests, validate DTOs, document routes, and delegate to services.
- Services own application rules and transaction boundaries.
- Repositories handle persistence; entities represent database records.
- Immutable request and response DTOs keep API data separate from persistence entities.
- MapStruct maps entities to response DTOs.
- `ApiExceptionHandler` returns RFC 9457 `ProblemDetail` responses for request, application, and data-conflict errors.
- A responsive vanilla HTML/CSS/JavaScript client is served by Spring Boot at `/`; it calls the same authenticated API as other clients.

## Run with Docker Compose

Prerequisites: Docker Compose. Java 21 is required when running Maven directly or executing local tests.

Create a persistent local `.env` file and set strong, URL-safe values for the database and JWT secrets:

```bash
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
```

Put the first value in `POSTGRES_PASSWORD` and the second in `JWT_SECRET`. Keep `.env` private; it is ignored by git. `JWT_SECRET` must be at least 32 bytes. Keep the same database password between runs while reusing the named database volume.

Build and start PostgreSQL, the API, and pgweb:

```bash
docker compose up --build -d
```

- API: <http://localhost:8080>
- Reading shelf: <http://localhost:8080/>
- Health: <http://localhost:8080/actuator/health>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- pgweb: <http://localhost:8081>

Flyway applies migrations on startup. If updating a database that already contains the former schema, back it up first; the application baselines that schema at version 1 and applies newer migrations. `docker compose down` stops services but preserves the named database volume. Do not use `docker compose down -v` unless you intend to delete local data.

To run the application directly with Maven, start PostgreSQL first and load the same `.env` values into the shell:

```bash
set -a
. ./.env
set +a
./mvnw spring-boot:run
```

The application has one runtime configuration in `application.yaml` and uses PostgreSQL. Tests load a separate H2 configuration from `src/test/resources/application.yaml`; no Spring profile switching is needed.

## API workflows

Every route except registration, login, health, static client assets, and API documentation requires a valid bearer token. Successful responses use standard HTTP status codes with resource DTOs or paginated Spring `Page` results; errors use Problem Details with field-level validation messages when applicable. Responses include an `X-Request-Id` header for log correlation.

| Workflow | Routes |
|---|---|
| Authentication | `POST /api/auth/register`, `POST /api/auth/login` |
| Profile | `GET /api/users/me`, `PATCH /api/users/me`, `PATCH /api/users/me/password` |
| Reader search | `GET /api/users?query=reader&page=0&size=20` |
| Books | `POST /api/books`, `GET /api/books`, `GET /api/books/{bookId}` |
| Shelves | `GET /api/users/me/shelf`, `GET /api/users/{userId}/shelf`, `POST /api/users/me/shelf`, `PATCH /api/users/me/shelf/{entryId}`, `DELETE /api/users/me/shelf/{entryId}` |
| Friend requests | `POST /api/users/me/friend-requests`, `GET /api/users/me/friend-requests/incoming`, `GET /api/users/me/friend-requests/outgoing`, `POST /api/users/me/friend-requests/{id}/accept`, `POST /api/users/me/friend-requests/{id}/decline`, `DELETE /api/users/me/friend-requests/{id}`, `GET /api/users/me/friends` |
| Reviews | `POST`, `PUT`, and `DELETE /api/users/me/shelf/{entryId}/review`; `GET /api/shelf-entries/{entryId}/review`; `GET /api/users/{userId}/reviews` |

Book and reader searches, shelves, and review lists are paginated. Page numbering starts at zero and page sizes are limited to 100. Book and shelf list routes accept documented sort fields and `asc` or `desc` direction.

Flyway seeds 50 popular fantasy, action, thriller, and detective books. Their short descriptions are stored in the catalog, and cover images link to Open Library.

### Privacy and ownership

- Reader search returns only reader IDs and display names. Email addresses and full profiles are returned only to the authenticated account owner.
- Shelf entries default to `PRIVATE`; their owner can choose `FRIENDS` or `PUBLIC`.
- `FRIENDS` means an accepted friendship. Reviews inherit their shelf entry's visibility.
- Only shelf owners can change shelf status/visibility or manage their reviews.
- Unavailable or unauthorized shelf entries, reviews, and friend requests return `404` to avoid exposing private resource existence.

Example: add a book to your shelf:

```bash
curl -X POST http://localhost:8080/api/users/me/shelf \
  -H "Authorization: Bearer <access-token>" \
  -H "Content-Type: application/json" \
  -d '{"bookId":1,"status":"WANT_TO_READ","visibility":"PRIVATE"}'
```

An importable Postman collection covering the core workflows is at `postman/social-reading-tracker.postman_collection.json`.

## Configuration and conventions

The application automatically imports an optional root `.env` file, so IntelliJ can use the local database and JWT settings without extra run-configuration variables (keep the run configuration's working directory at the project root). `POSTGRES_URL` and `POSTGRES_USER` default to `jdbc:postgresql://localhost:5432/bookapi` and `postgres`; `POSTGRES_PASSWORD` and `JWT_SECRET` must be set in `.env` or the process environment. `JWT_EXPIRATION` optionally sets the token lifetime as an ISO-8601 duration (default `PT1H`). Never commit `.env`.

Timestamps use Java `Instant` and PostgreSQL `TIMESTAMPTZ`, with Hibernate JDBC configured for UTC. IDs are generated database `BIGSERIAL` values. API routes use the `/api` prefix; a version prefix can be introduced if a breaking API version becomes necessary.

The browser client keeps the bearer token in tab-scoped `sessionStorage` and clears it on sign-out. Serve it over HTTPS outside local development; as with any browser-held bearer token, a script injection could expose the active token.

Run the automated suite with:

```bash
./mvnw test
```

See [REQUIREMENTS.md](REQUIREMENTS.md) for implementation status and the product roadmap.

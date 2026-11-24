# Social Reading Tracker

A backend-first social reading app for keeping track of books and sharing reading activity with friends. Users will be able to save books they want to read, are reading, or have read; connect with friends; and share reviews and comments. The project is inspired by social reading communities, while defining its own product and identity.

The application is at the foundation stage. It has a Spring Boot application, PostgreSQL configuration, a health endpoint, reader-domain entities and DTOs, and Flyway migrations for users, books, personal shelves, friendships, comments, and reviews. User authentication and the reading and social APIs are not implemented yet.

## Technology

- Java 21
- Spring Boot and Maven
- Spring Web MVC, Spring Data JPA, and Jakarta Validation
- PostgreSQL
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
./mvnw spring-boot:run
```

The credentials in the Compose file are for local development only; do not use them in a deployed environment. Hibernate validates the database schema managed by Flyway; it does not modify the schema automatically.

## Project plan

See [REQUIREMENTS.md](REQUIREMENTS.md) for the phased implementation plan, planned user workflows, and definition of done.

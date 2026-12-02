# Spring Boot learning project

A Java 25 Spring Boot backend for practising REST APIs, Spring Data JPA, PostgreSQL configuration, validation, pagination, OpenAPI documentation, and HTTP Basic authentication. A React Native client is planned.

## Implemented API

| Method and route | Behaviour |
|---|---|
| `GET /hello` | Returns a greeting. |
| `POST /api/v1/todo/create` | Saves a valid Todo and returns HTTP 201. |
| `GET /api/v1/todo/{id}` | Returns a Todo with HTTP 200; the handler catches runtime exceptions and returns an empty 404. |
| `GET /api/v1/todo` | Returns all Todos as a JSON array. |
| `GET /api/v1/todo/page?page=0&size=20` | Returns a Spring Data `Page<Todo>`; both query parameters are required and page numbers start at zero. |
| `PUT /api/v1/todo/{id}` | Validates the request, loads the existing Todo using the path ID, copies title/description/completion, and returns HTTP 200. A body ID does not select or change the stored record. |
| `DELETE /api/v1/todo/{id}` | Loads and deletes the Todo; success returns HTTP 200 with an empty body. |

Both `title` and `description` must contain non-whitespace text. `@NotBlank` defines the constraints and `@Valid` triggers request validation for create and update. Invalid bodies receive HTTP 400 before persistence.

The entity uses Lombok `@Data`. Maven explicitly registers its annotation processor, and Spring Boot manages its version and the SLF4J logging API version. After changing annotation-processor settings, run `.\mvnw.cmd clean test` once to discard stale compiled classes.

## Run locally on Windows

Use a JDK compatible with the Java 25 build target. Start the application through `HelloWorldApplication`. Controllers, services, and repositories are organized into their corresponding packages beneath the application package. The unused standalone `Main` exercise has been removed.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The application listens on port 8090. Normal runs use PostgreSQL. Supply `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` through environment variables or the ignored `src/main/resources/application-local.properties` file. `DB_USERNAME` defaults to `postgres` when no value is supplied.

The optional local file uses property keys named `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Values previously configured locally are preserved there. Environment variables take precedence over those local values. Keep passwords out of tracked files, logs, screenshots, and commits.

The configured PostgreSQL database must already exist. Hibernate uses `ddl-auto=update` for this learning setup; versioned schema migrations and production configuration are future work. SQL logging is enabled for development. H2 remains available for automated tests and is not the normal runtime datasource.

## API documentation

The springdoc Web MVC UI starter provides:

- OpenAPI JSON: `http://localhost:8090/v3/api-docs`
- Swagger UI: `http://localhost:8090/swagger-ui/index.html`

Swagger's request actions call the API and can change data. Use a development database.

The read-one operation documents HTTP 200 and 404 responses, and the Todo title schema includes an example value. These annotations describe the API; controller and service code still determine its behaviour.

## HTTP Basic authentication

`SecurityConfig` requires authentication for every request, including Todo routes, `/hello`, OpenAPI JSON, and Swagger UI. Supply your local API account through HTTP Basic authentication. Its settings use `APP_USERNAME` (default `admin`) and `APP_PASSWORD` from environment variables or the ignored local properties file. Your existing API account values are preserved locally; no runtime password is tracked.

The API account is separate from the PostgreSQL account configured by `DB_USERNAME` and `DB_PASSWORD`. This learning setup uses Spring Boot's configured in-memory user; registration, database-backed accounts, and per-user task ownership are not implemented.

The current filter chain explicitly disables CSRF protection. This is the course's current configuration, not a complete browser or production security design. Review CSRF and session behaviour for the chosen client, and use HTTPS before sending Basic credentials beyond local development. Base64 encoding of Basic credentials is not encryption.

For a local account still named `admin`, this command prompts for its API password rather than storing the password in command history:

```powershell
curl.exe --user admin http://localhost:8090/api/v1/todo
```

## Verification and remaining work

Tests use dedicated H2 settings and public test-only authentication fixtures under `src/test/resources`, so they do not require real credentials or modify a personal database. They cover context startup, authenticated HTTP CRUD, updates selected by path ID even when the body ID conflicts, pagination, validation failures, generated API documentation, and HTTP 401 for missing/incorrect credentials. Security filters remain enabled in the tests.

The current API is still a learning implementation:

- Updates still accept an entity-shaped body; request/response DTOs remain future work. The service now loads the path ID first, so updates do not intentionally create records for missing IDs.
- The GET handler treats every runtime exception as not found. Missing update/delete records need a deliberate, shared error contract.
- Pagination has no documented maximum size, default values, deterministic sort, or dedicated invalid-range handling.
- Pagination currently exposes the framework's page JSON representation; a stable response DTO is future work.
- Request/response DTOs, length constraints, migrations, account registration, and task ownership remain future work.

The earlier `/get` and `TodoId` query-parameter demo handlers have been removed. Build output, IDE files, and local credentials are excluded from Git.

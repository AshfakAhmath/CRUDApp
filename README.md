# Spring Boot learning project

A Java 25 Spring Boot project for practicing REST controllers, dependency injection, and Spring Data JPA with an in-memory H2 database.

## Current progress

- `/hello` returns a greeting.
- `Todo` is a JPA entity and `TodoRepository` extends `JpaRepository<Todo, Long>`.
- `POST /api/v1/todo/create` saves a Todo to the database and returns the saved entity with HTTP 201.
- `GET /api/v1/todo/{id}` reads a Todo by ID and returns it with HTTP 200. A missing ID currently raises a generic runtime exception; a dedicated HTTP 404 response is not implemented yet.
- Lombok `@Data` supplies accessors for the Todo fields, including the `complete` flag.
- `GET /api/v1/todo/get` returns the placeholder text `Todo`. The query-parameter, update, and delete routes are also learning placeholders; listing all Todos, updates, deletion, and pagination are not implemented yet.

## Run locally

Install a JDK compatible with the Java 25 build target, then use the Maven wrapper from the project directory:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The application runs at `http://localhost:8090`. Use `HelloWorldApplication` as the application entry point. The standalone `Main` class is an earlier exercise and does not initialize Spring dependency injection.

## Database configuration

H2 uses `jdbc:h2:mem:tododb`; its data lasts only for the running application. The H2 console is at `http://localhost:8090/h2-console`.

Tracked configuration defaults to username `sa` and an empty password for local H2 practice. Set `DB_USERNAME` and `DB_PASSWORD` to override these defaults. Existing local credentials are retained in the ignored file `src/main/resources/application-local.properties`, which is loaded automatically when present. Values in that file override the corresponding defaults and placeholders in `application.properties`; remove those local entries to use `DB_USERNAME` and `DB_PASSWORD` instead.

Keep passwords, tokens, and private keys out of Git. Build output, IDE settings, local configuration, and local database files are ignored.

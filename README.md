# Spring Boot learning project

A Java 25 Spring Boot project for practicing REST controllers, dependency injection, and Spring Data JPA with an in-memory H2 database.

The PostgreSQL JDBC driver has also been added as a dependency. The current application configuration still selects H2; a PostgreSQL connection has not been configured or verified yet.

## Current progress

- `/hello` returns a greeting.
- `Todo` is a JPA entity and `TodoRepository` extends `JpaRepository<Todo, Long>`.
- `POST /api/v1/todo/create` saves a Todo to the database and returns the saved entity with HTTP 201.
- `GET /api/v1/todo/{id}` reads a Todo by ID and returns HTTP 200, or an empty HTTP 404 response when the service throws a runtime exception.
- `GET /api/v1/todo` returns all Todos as a JSON array.
- `PUT /api/v1/todo` passes the request entity, including its ID, to `save` and returns HTTP 200. Use an existing ID to update a saved Todo; missing-ID handling and input validation are not implemented yet.
- `DELETE /api/v1/todo/{id}` loads and deletes the Todo, returning HTTP 200 with an empty body. Missing-ID errors are not mapped to a dedicated response on this route.
- Lombok `@Data` supplies accessors for the Todo fields, including the `complete` flag.
- The earlier `/get` and `TodoId` query-parameter demo handlers have been removed. Pagination, request DTOs, and validation are still future work. The GET handler currently catches every runtime exception as 404, so a specific not-found exception and shared error handler are useful next improvements.

The tests include context startup and an HTTP integration test covering empty listing, creation, lookup, listing, updating an existing Todo, deletion, and lookup after deletion using an isolated H2 database.

The Maven compiler configuration explicitly registers Lombok as an annotation processor, which is required on JDK 23 and later. Spring Boot manages the Lombok version used by the dependency and processor.

After changing annotation-processor settings, run `.\mvnw.cmd clean test` once to rebuild any classes compiled with the old configuration.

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

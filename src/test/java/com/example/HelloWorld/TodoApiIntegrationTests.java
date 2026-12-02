package com.example.HelloWorld;

import com.example.HelloWorld.models.Todo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:todo-api-integration"
)
class TodoApiIntegrationTests {

    @Value("${local.server.port}")
    private int port;

    @Value("${spring.security.user.name}")
    private String username;

    @Value("${spring.security.user.password}")
    private String password;

    @Test
    void createsListsUpdatesAndDeletesTodoOverHttp() {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api/v1/todo")
                .defaultHeaders(headers -> headers.setBasicAuth(username, password)).build();

        ResponseEntity<Todo[]> initialList = client.get().retrieve().toEntity(Todo[].class);
        assertEquals(HttpStatus.OK, initialList.getStatusCode());
        assertNotNull(initialList.getBody());
        assertEquals(0, initialList.getBody().length);

        Todo request = new Todo();
        request.setTitle("Practise CRUD");
        request.setDescription("Verify the API and persistence together");
        request.setComplete(false);

        ResponseEntity<Todo> creation = client.post().uri("/create")
                .body(request).retrieve().toEntity(Todo.class);
        assertEquals(HttpStatus.CREATED, creation.getStatusCode());
        Todo created = creation.getBody();
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        long id = created.getId();

        ResponseEntity<Todo> read = client.get().uri("/{id}", id)
                .retrieve().toEntity(Todo.class);
        assertEquals(HttpStatus.OK, read.getStatusCode());
        assertNotNull(read.getBody());
        assertEquals(id, read.getBody().getId());
        assertEquals("Practise CRUD", read.getBody().getTitle());
        assertEquals(request.getDescription(), read.getBody().getDescription());
        assertFalse(read.getBody().isComplete());

        Todo[] todos = client.get().retrieve().body(Todo[].class);
        assertNotNull(todos);
        assertEquals(1, todos.length);
        assertEquals(id, todos[0].getId());

        created.setTitle("CRUD verified");
        created.setComplete(true);
        // The path selects the record; a conflicting body ID must be ignored.
        created.setId(id + 1000);
        ResponseEntity<Todo> update = client.put().uri("/{id}", id).body(created)
                .retrieve().toEntity(Todo.class);
        assertEquals(HttpStatus.OK, update.getStatusCode());
        assertNotNull(update.getBody());
        assertEquals(id, update.getBody().getId());

        Todo updated = client.get().uri("/{id}", id).retrieve().body(Todo.class);
        assertNotNull(updated);
        assertEquals("CRUD verified", updated.getTitle());
        assertEquals(request.getDescription(), updated.getDescription());
        assertTrue(updated.isComplete());

        ResponseEntity<Void> deletion = client.delete().uri("/{id}", id)
                .retrieve().toBodilessEntity();
        assertEquals(HttpStatus.OK, deletion.getStatusCode());
        assertThrows(HttpClientErrorException.NotFound.class,
                () -> client.get().uri("/{id}", id).retrieve().toBodilessEntity());

        Todo[] remaining = client.get().retrieve().body(Todo[].class);
        assertNotNull(remaining);
        assertEquals(0, remaining.length);
    }

    @Test
    void returnsPagedTodoContentAndMetadata() {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api/v1/todo")
                .defaultHeaders(headers -> headers.setBasicAuth(username, password)).build();
        List<Todo> created = new ArrayList<>();
        try {
            for (int i = 0; i < 3; i++) {
                Todo request = new Todo();
                request.setTitle("Pagination task " + i);
                request.setDescription("Verify page boundaries and totals");
                Todo saved = client.post().uri("/create").body(request)
                        .retrieve().body(Todo.class);
                assertNotNull(saved);
                created.add(saved);
            }
            ResponseEntity<Map> response = client.get().uri("/page?page=0&size=2")
                    .retrieve().toEntity(Map.class);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            Map<?, ?> first = response.getBody();
            assertNotNull(first);
            assertEquals(2, ((List<?>) first.get("content")).size());
            assertEquals(0, ((Number) first.get("number")).intValue());
            assertEquals(3, ((Number) first.get("totalElements")).longValue());
            assertEquals(2, ((Number) first.get("totalPages")).intValue());
            Map<?, ?> second = client.get().uri("/page?page=1&size=2")
                    .retrieve().body(Map.class);
            assertNotNull(second);
            assertEquals(1, ((List<?>) second.get("content")).size());
            assertEquals(1, ((Number) second.get("number")).intValue());
            Map<?, ?> beyondEnd = client.get().uri("/page?page=5&size=2")
                    .retrieve().body(Map.class);
            assertNotNull(beyondEnd);
            assertTrue(((List<?>) beyondEnd.get("content")).isEmpty());
        } finally {
            for (Todo todo : created) {
                client.delete().uri("/{id}", todo.getId()).retrieve().toBodilessEntity();
            }
        }
    }

    @Test
    void rejectsBlankAndMissingFieldsBeforeSaving() {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api/v1/todo")
                .defaultHeaders(headers -> headers.setBasicAuth(username, password)).build();
        Todo[] before = client.get().retrieve().body(Todo[].class);
        assertNotNull(before);
        Todo blankTitle = new Todo();
        blankTitle.setTitle("   ");
        blankTitle.setDescription("Description is present");
        Todo blankDescription = new Todo();
        blankDescription.setTitle("Title is present");
        blankDescription.setDescription("   ");
        Todo missingFields = new Todo();
        for (Todo invalid : List.of(blankTitle, blankDescription, missingFields)) {
            assertThrows(HttpClientErrorException.BadRequest.class,
                    () -> client.post().uri("/create").body(invalid).retrieve().toBodilessEntity());
            assertThrows(HttpClientErrorException.BadRequest.class,
                    () -> client.put().uri("/{id}", 123L).body(invalid).retrieve().toBodilessEntity());
        }
        Todo[] after = client.get().retrieve().body(Todo[].class);
        assertNotNull(after);
        assertEquals(before.length, after.length);
    }

    @Test
    void publishesOpenApiAndSwaggerUi() {
        RestClient client = RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password)).build();
        ResponseEntity<Map> specification = client.get().uri("/v3/api-docs")
                .retrieve().toEntity(Map.class);
        assertEquals(HttpStatus.OK, specification.getStatusCode());
        assertNotNull(specification.getBody());
        assertNotNull(specification.getBody().get("openapi"));
        Map<?, ?> paths = (Map<?, ?>) specification.getBody().get("paths");
        assertNotNull(paths);
        assertTrue(paths.containsKey("/api/v1/todo/page"));
        assertTrue(paths.containsKey("/api/v1/todo/create"));
        Map<?, ?> readOperation = (Map<?, ?>) ((Map<?, ?>) paths.get("/api/v1/todo/{id}")).get("get");
        Map<?, ?> responses = (Map<?, ?>) readOperation.get("responses");
        assertTrue(responses.containsKey("200"));
        assertEquals("Todo was not found!", ((Map<?, ?>) responses.get("404")).get("description"));
        Map<?, ?> components = (Map<?, ?>) specification.getBody().get("components");
        Map<?, ?> schemas = (Map<?, ?>) components.get("schemas");
        Map<?, ?> todoSchema = (Map<?, ?>) schemas.get("Todo");
        Map<?, ?> fields = (Map<?, ?>) todoSchema.get("properties");
        assertEquals("Completed Spring Boot", ((Map<?, ?>) fields.get("title")).get("example"));
        ResponseEntity<String> ui = client.get().uri("/swagger-ui/index.html")
                .retrieve().toEntity(String.class);
        assertEquals(HttpStatus.OK, ui.getStatusCode());
        assertNotNull(ui.getHeaders().getContentType());
        assertTrue(MediaType.TEXT_HTML.isCompatibleWith(ui.getHeaders().getContentType()));
        assertNotNull(ui.getBody());
        assertTrue(ui.getBody().contains("Swagger UI"));
    }

    @Test
    void rejectsMissingAndInvalidBasicCredentials() {
        RestClient anonymous = RestClient.builder().baseUrl("http://localhost:" + port).build();
        for (String path : List.of("/api/v1/todo", "/v3/api-docs", "/swagger-ui/index.html")) {
            HttpClientErrorException.Unauthorized error = assertThrows(
                    HttpClientErrorException.Unauthorized.class,
                    () -> anonymous.get().uri(path).retrieve().toBodilessEntity());
            assertNotNull(error.getResponseHeaders());
            String challenge = error.getResponseHeaders().getFirst("WWW-Authenticate");
            assertNotNull(challenge);
            assertTrue(challenge.startsWith("Basic "));
        }
        RestClient wrongPassword = RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password + "-wrong")).build();
        assertThrows(HttpClientErrorException.Unauthorized.class,
                () -> wrongPassword.get().uri("/api/v1/todo").retrieve().toBodilessEntity());
    }
}

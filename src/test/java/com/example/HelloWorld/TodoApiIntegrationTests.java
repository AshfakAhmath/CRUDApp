package com.example.HelloWorld;

import com.example.HelloWorld.models.Todo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:todo-api-integration"
)
class TodoApiIntegrationTests {

    @Value("${local.server.port}")
    private int port;

    @Test
    void createsListsUpdatesAndDeletesTodoOverHttp() {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api/v1/todo")
                .build();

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
        ResponseEntity<Todo> update = client.put().body(created)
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
}

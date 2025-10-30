package dev.danvega.resttest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/*
 * 2: Controller delegates to a service
 * We need to mock the service, but we aren't bringing in Spring
 *   - Testing controller logic in complete isolation
 *   - Fastest possible tests
 *   - Don't need Spring features (validation, security, filters)
 *   - Want to mock all dependencies
 */
public class TodoControllerMockTest {

    RestTestClient client;
    TodoService todoService;

    @BeforeEach
    public void setup() {
        // we have to mock this, no mockbean available because spring is not involved
        todoService = Mockito.mock(TodoService.class);
        when(todoService.findAll()).thenReturn(
                List.of(new Todo(1L, 1L, "First Todo", true))
        );
        client = RestTestClient.bindToController(new TodoController(todoService)).build();
    }

    @Test
    public void findAllTodos() {
        List<Todo> todos = client.get()
                .uri("/api/todos/")
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<Todo>>() {})
                .returnResult()
                .getResponseBody();

        assertEquals(1, todos.size());
        assertEquals("First Todo", todos.get(0).title());
    }


}

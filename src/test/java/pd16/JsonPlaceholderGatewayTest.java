package pd16;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import pd16.model.User;
import pd16.service.JsonPlaceholderGateway;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JsonPlaceholderGatewayTest {

    @SneakyThrows
    @Test
    void shouldReturnOnlyIncompleteTodos() {
        HttpClient httpClient = mock(HttpClient.class);
        ObjectMapper objectMapper = new ObjectMapper();
        HttpResponse<String> response = mock(HttpResponse.class);
        String json = """
                [
                    {"userId": 1, "id": 1, "title": "Task 1", "completed": false},
                    {"userId": 1, "id": 2, "title": "Task 2", "completed": true}
                ]
                """;
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);
        JsonPlaceholderGateway gateway = new JsonPlaceholderGateway(httpClient, objectMapper);
        var todos = gateway.getTodos(1L);
        assertEquals(1, todos.size());
        assertFalse(todos.get(0).isCompleted());
        assertEquals("Task 1", todos.get(0).getTitle());
    }

    @SneakyThrows
    @Test
    void shouldReturnThreeLatestPostsSortedByIdDescending() {
        HttpClient httpClient = mock(HttpClient.class);
        ObjectMapper objectMapper = new ObjectMapper();
        HttpResponse<String> response = mock(HttpResponse.class);
        String json = """
                [
                    {"userId": 1, "id": 1, "title": "Post 1", "body": "Body 1"},
                    {"userId": 1, "id": 5, "title": "Post 5", "body": "Body 5"},
                    {"userId": 1, "id": 3, "title": "Post 3", "body": "Body 3"},
                    {"userId": 1, "id": 2, "title": "Post 2", "body": "Body 2"},
                    {"userId": 1, "id": 4, "title": "Post 4", "body": "Body 4"}
                ]
                """;
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);
        JsonPlaceholderGateway gateway = new JsonPlaceholderGateway(httpClient, objectMapper);
        var posts = gateway.getPosts(1L);
        assertEquals(3, posts.size());
        assertEquals(5L, posts.get(0).getId());
        assertEquals(4L, posts.get(1).getId());
        assertEquals(3L, posts.get(2).getId());
    }

    @SneakyThrows
    @Test
    void shouldReturnUserFromJsonResponse() {
        HttpClient httpClient = mock(HttpClient.class);
        ObjectMapper objectMapper = new ObjectMapper();
        HttpResponse<String> response = mock(HttpResponse.class);
        String json = """
                {
                    "id": 1,
                    "name": "Jan Kowalski",
                    "username": "jankowalski",
                    "email": "jan.kowalski@example.com",
                    "address": {
                        "street": "Marszałkowska",
                        "city": "Warszawa",
                        "geo": {
                            "lat": "52.2297",
                            "lng": "21.0122"
                        }
                    }
                }
                """;
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);
        JsonPlaceholderGateway gateway = new JsonPlaceholderGateway(httpClient, objectMapper);
        User user = gateway.getUser(1L);
        assertNotNull(user);
        assertEquals(1L, user.getId());
        assertEquals("Jan Kowalski", user.getName());
        assertEquals("jankowalski", user.getUsername());
        assertEquals("jan.kowalski@example.com", user.getEmail());
        assertEquals("Warszawa", user.getAddress().city());
    }

}

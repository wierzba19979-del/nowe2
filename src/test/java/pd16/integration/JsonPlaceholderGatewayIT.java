package pd16.integration;

import org.junit.jupiter.api.Test;
import pd16.model.Post;
import pd16.model.Todo;
import pd16.model.User;
import pd16.service.JsonPlaceholderGateway;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonPlaceholderGatewayIT {
    private final JsonPlaceholderGateway gateway =
            new JsonPlaceholderGateway(
                    HttpClient.newHttpClient(),
                    new ObjectMapper()
            );

    @Test
    void shouldFetchRealUser() throws Exception {
        User user = gateway.getUser(1L);

        assertNotNull(user);
        assertEquals(1L, user.getId());
        assertNotNull(user.getName());
        assertNotNull(user.getEmail());
    }

    @Test
    void shouldFetchIncompleteTodos() throws Exception {
        List<Todo> todos = gateway.getTodos(1L);

        assertNotNull(todos);
        assertFalse(todos.isEmpty());
        assertTrue(todos.stream().noneMatch(Todo::isCompleted));
    }

    @Test
    void shouldFetchThreeLatestPosts() throws Exception {
        List<Post> posts = gateway.getPosts(1L);

        assertNotNull(posts);
        assertEquals(3, posts.size());
        assertTrue(posts.get(0).getId() > posts.get(1).getId());
        assertTrue(posts.get(1).getId() > posts.get(2).getId());
    }
}

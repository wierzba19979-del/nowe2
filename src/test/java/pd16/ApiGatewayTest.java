package pd16;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import pd16.model.*;
import pd16.service.ApiGateway;
import pd16.service.CountryGateway;
import pd16.service.JsonPlaceholderGateway;
import pd16.service.WeatherGateway;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiGatewayTest {

    @SneakyThrows
    @Test
    void shouldReturnCompleteUserReport() {
        JsonPlaceholderGateway jsonPlaceholderGateway = mock(JsonPlaceholderGateway.class);
        WeatherGateway weatherGateway = mock(WeatherGateway.class);
        CountryGateway countryGateway = mock(CountryGateway.class);
        ApiGateway apiGateway = new ApiGateway(
                jsonPlaceholderGateway,
                weatherGateway,
                countryGateway
        );
        User user = new User();
        user.setId(1L);
        user.setName("Jan Kowalski");
        List<Todo> todos = List.of(new Todo());
        List<Post> posts = List.of(new Post());
        Weather weather = new Weather(18.5, 12.3, 2);
        Country country = new Country(
                "Poland",
                "Warsaw",
                "Europe",
                "PL",
                37700000L
        );
        when(jsonPlaceholderGateway.getUser(1L)).thenReturn(user);
        when(jsonPlaceholderGateway.getTodos(1L)).thenReturn(todos);
        when(jsonPlaceholderGateway.getPosts(1L)).thenReturn(posts);
        when(weatherGateway.getWeather(user)).thenReturn(weather);
        when(countryGateway.getCountry("Poland")).thenReturn(country);
        UserReport report = apiGateway.getUserReport(1L);
        assertNotNull(report);
        assertEquals(user, report.user());
        assertEquals(todos, report.todos());
        assertEquals(posts, report.posts());
        assertEquals(weather, report.weather());
        assertEquals(country, report.country());
        verify(jsonPlaceholderGateway).getUser(1L);
        verify(jsonPlaceholderGateway).getTodos(1L);
        verify(jsonPlaceholderGateway).getPosts(1L);
        verify(weatherGateway).getWeather(user);
        verify(countryGateway).getCountry("Poland");
    }

    @Test
    void shouldReturnReportWhenWeatherApiFails() throws Exception {
        JsonPlaceholderGateway jsonPlaceholderGateway = mock(JsonPlaceholderGateway.class);
        WeatherGateway weatherGateway = mock(WeatherGateway.class);
        CountryGateway countryGateway = mock(CountryGateway.class);
        ApiGateway apiGateway = new ApiGateway(
                jsonPlaceholderGateway,
                weatherGateway,
                countryGateway
        );
        User user = new User();
        user.setId(1L);
        user.setName("Jan Kowalski");
        List<Todo> todos = List.of(new Todo());
        List<Post> posts = List.of(new Post());
        Country country = new Country(
                "Poland",
                "Warsaw",
                "Europe",
                "PL",
                37700000L
        );
        when(jsonPlaceholderGateway.getUser(1L)).thenReturn(user);
        when(jsonPlaceholderGateway.getTodos(1L)).thenReturn(todos);
        when(jsonPlaceholderGateway.getPosts(1L)).thenReturn(posts);
        when(weatherGateway.getWeather(user))
                .thenThrow(new IOException("Weather API unavailable"));
        when(countryGateway.getCountry("Poland")).thenReturn(country);
        UserReport report = apiGateway.getUserReport(1L);
        assertNotNull(report);
        assertEquals(user, report.user());
        assertEquals(todos, report.todos());
        assertEquals(posts, report.posts());
        assertNull(report.weather());
        assertEquals(country, report.country());
        verify(countryGateway).getCountry("Poland");
    }

    @Test
    void shouldThrowExceptionForInvalidUserId() {
        JsonPlaceholderGateway jsonPlaceholderGateway = mock(JsonPlaceholderGateway.class);
        WeatherGateway weatherGateway = mock(WeatherGateway.class);
        CountryGateway countryGateway = mock(CountryGateway.class);
        ApiGateway apiGateway = new ApiGateway(
                jsonPlaceholderGateway,
                weatherGateway,
                countryGateway
        );
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> apiGateway.getUserReport(0L)
        );
        assertEquals(
                "User ID must be a positive number",
                exception.getMessage()
        );
        verifyNoInteractions(
                jsonPlaceholderGateway,
                weatherGateway,
                countryGateway
        );
    }

    @Test
    void shouldReturnReportWhenCountryApiFails() throws Exception {
        JsonPlaceholderGateway jsonPlaceholderGateway = mock(JsonPlaceholderGateway.class);
        WeatherGateway weatherGateway = mock(WeatherGateway.class);
        CountryGateway countryGateway = mock(CountryGateway.class);
        ApiGateway apiGateway = new ApiGateway(
                jsonPlaceholderGateway,
                weatherGateway,
                countryGateway
        );
        User user = new User();
        user.setId(1L);
        user.setName("Jan Kowalski");
        List<Todo> todos = List.of(new Todo());
        List<Post> posts = List.of(new Post());
        Weather weather = new Weather(18.5, 12.3, 2);
        when(jsonPlaceholderGateway.getUser(1L)).thenReturn(user);
        when(jsonPlaceholderGateway.getTodos(1L)).thenReturn(todos);
        when(jsonPlaceholderGateway.getPosts(1L)).thenReturn(posts);
        when(weatherGateway.getWeather(user)).thenReturn(weather);
        when(countryGateway.getCountry("Poland"))
                .thenThrow(new IOException("Country API unavailable"));
        UserReport report = apiGateway.getUserReport(1L);
        assertNotNull(report);
        assertEquals(user, report.user());
        assertEquals(todos, report.todos());
        assertEquals(posts, report.posts());
        assertEquals(weather, report.weather());
        assertNull(report.country());
        verify(weatherGateway).getWeather(user);
    }

}

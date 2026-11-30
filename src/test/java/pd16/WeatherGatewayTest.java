package pd16;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import pd16.model.*;
import pd16.service.WeatherGateway;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WeatherGatewayTest {

    @SneakyThrows
    @Test
    void shouldReturnWeatherFromApiResponse(){
        HttpClient httpClient = mock(HttpClient.class);
        ObjectMapper objectMapper = new ObjectMapper();
        HttpResponse<String> response = mock(HttpResponse.class);
        String json = """
                {
                    "current": {
                        "temperature_2m": 18.5,
                        "wind_speed_10m": 12.3,
                        "weather_code": 2
                    }
                }
                """;
        when(httpClient.send(any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);
        WeatherGateway gateway = new WeatherGateway(httpClient, objectMapper);
        User user = new User();
        Address address = new Address(
                "Marszałkowska",
                "Warszawa",
                new Point(52.2297, 21.0122)
        );
        user.setAddress(address);
        Weather weather = gateway.getWeather(user);
        assertNotNull(weather);
        assertEquals(18.5, weather.temperature());
        assertEquals(12.3, weather.windSpeed());
        assertEquals(2, weather.weatherCode());
    }
}

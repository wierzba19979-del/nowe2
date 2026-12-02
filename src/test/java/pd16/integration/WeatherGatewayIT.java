package pd16.integration;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import pd16.model.Address;
import pd16.model.Point;
import pd16.model.User;
import pd16.model.Weather;
import pd16.service.WeatherGateway;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;

import static org.junit.jupiter.api.Assertions.*;

class WeatherGatewayIT {

    private final WeatherGateway gateway =
            new WeatherGateway(
                    HttpClient.newHttpClient(),
                    new ObjectMapper()
            );

    @SneakyThrows
    @Test
    void shouldFetchRealWeather(){
        User user = new User();
        Address address = new Address(
                "Marszałkowska",
                "Warszawa",
                new Point(52.2297, 21.0122)
        );
        user.setAddress(address);
        Weather weather = gateway.getWeather(user);

        assertNotNull(weather);
        assertTrue(Double.isFinite(weather.temperature()));
        assertTrue(Double.isFinite(weather.windSpeed()));
        assertTrue(weather.weatherCode() >= 0);
    }
}


package pd16;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import pd16.model.Country;
import pd16.service.CountryGateway;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CountryGatewayTest {

    @SneakyThrows
    @Test
    void shouldReturnCountryFromApiResponse() {
        HttpClient httpClient = mock(HttpClient.class);
        ObjectMapper objectMapper = new ObjectMapper();
        HttpResponse<String> response = mock(HttpResponse.class);
        String json = """
                [
                    {
                        "name": {
                            "common": "Poland"
                        },
                        "capital": ["Warsaw"],
                        "region": "Europe",
                        "cca2": "PL",
                        "population": 37700000
                    }
                ]
                """;
        when(httpClient.send(any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);
        CountryGateway gateway = new CountryGateway(httpClient, objectMapper);
        Country country = gateway.getCountry("Poland");
        assertNotNull(country);
        assertEquals("Poland", country.name());
        assertEquals("Warsaw", country.capital());
        assertEquals("Europe", country.region());
        assertEquals("PL", country.cca2());
        assertEquals(37700000L, country.population());
    }


    @SneakyThrows
    @Test
    void shouldThrowExceptionWhenCountryNotFound() {
        HttpClient httpClient = mock(HttpClient.class);
        ObjectMapper objectMapper = new ObjectMapper();
        HttpResponse<String> response = mock(HttpResponse.class);
        String json = "[]";
        when(httpClient.send(any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);
        CountryGateway gateway =
                new CountryGateway(httpClient, objectMapper);
        IOException exception = assertThrows(
                IOException.class,
                () -> gateway.getCountry("Atlantis")
        );
        assertEquals("Country not found: Atlantis", exception.getMessage());
    }
}



package pd16.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import pd16.model.UserReport;
import pd16.service.ApiGateway;
import pd16.service.CountryGateway;
import pd16.service.JsonPlaceholderGateway;
import pd16.service.WeatherGateway;

import java.net.http.HttpClient;

import static org.junit.jupiter.api.Assertions.*;

class ApiGatewayIT {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final ApiGateway gateway = new ApiGateway(
            new JsonPlaceholderGateway(httpClient, objectMapper),
            new WeatherGateway(httpClient, objectMapper),
            new CountryGateway(httpClient, objectMapper)
    );

    @Test
    void shouldFetchCompleteUserReport() throws Exception {
        UserReport report = gateway.getUserReport(1L);

        assertNotNull(report);
        assertNotNull(report.user());
        assertEquals(1L, report.user().getId());
        assertNotNull(report.todos());
        assertFalse(report.todos().isEmpty());
        assertNotNull(report.posts());
        assertEquals(3, report.posts().size());
        assertNotNull(report.weather());
        assertTrue(Double.isFinite(report.weather().temperature()));
        assertTrue(Double.isFinite(report.weather().windSpeed()));
    }
}

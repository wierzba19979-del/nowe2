package pd16.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherResponse(Current current) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Current(
            @JsonProperty("temperature_2m")
            double temperature,

            @JsonProperty("wind_speed_10m")
            double windSpeed,

            @JsonProperty("weather_code")
            int weatherCode
    ) {}
}
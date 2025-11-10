package org.example.touristassistant.client;

import org.example.touristassistant.model.WeatherData;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
public class WeatherClient {

    private final WebClient weatherWebClient;

    public WeatherClient(WebClient weatherWebClient) {
        this.weatherWebClient = weatherWebClient;
    }

    public WeatherData getWeather(double lat, double lon) {
        Map response = weatherWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("latitude", lat)
                        .queryParam("longitude", lon)
                        .queryParam("current_weather", true)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        Map current = (Map) response.get("current_weather");

        // Hent temperatur
        Double temperature = current.get("temperature") != null ? (Double) current.get("temperature") : 0.0;

        // Du kan oversætte weathercode til tekst (for nu bruger vi "delvist skyet")
        String condition = "delvist skyet";

        return new WeatherData(condition, temperature);
    }
}

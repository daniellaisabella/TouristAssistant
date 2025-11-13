package org.example.touristassistant.client;

import org.example.touristassistant.model.WeatherData;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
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
        Integer weatherCode = current.get("weathercode") != null ? ((Number) current.get("weathercode")).intValue() : -1;

        String condition = getWeatherDescription(weatherCode);

        return new WeatherData(condition, temperature);
    }

    private String getWeatherDescription(int code) {
        Map<Integer, String> weatherCodes = new HashMap<>();
        weatherCodes.put(0, "Clear sky");
        weatherCodes.put(1, "Mainly clear");
        weatherCodes.put(2, "Partly cloudy");
        weatherCodes.put(3, "Overcast");
        weatherCodes.put(45, "Fog");
        weatherCodes.put(48, "Depositing rime fog");
        weatherCodes.put(51, "Light drizzle");
        weatherCodes.put(53, "Moderate drizzle");
        weatherCodes.put(55, "Dense drizzle");
        weatherCodes.put(56, "Light freezing drizzle");
        weatherCodes.put(57, "Dense freezing drizzle");
        weatherCodes.put(61, "Slight rain");
        weatherCodes.put(63, "Moderate rain");
        weatherCodes.put(65, "Heavy rain");
        weatherCodes.put(66, "Light freezing rain");
        weatherCodes.put(67, "Heavy freezing rain");
        weatherCodes.put(71, "Slight snowfall");
        weatherCodes.put(73, "Moderate snowfall");
        weatherCodes.put(75, "Heavy snowfall");
        weatherCodes.put(77, "Snow grains");
        weatherCodes.put(80, "Slight rain shower");
        weatherCodes.put(81, "Moderate rain shower");
        weatherCodes.put(82, "Violent rain shower");
        weatherCodes.put(85, "Slight snow shower");
        weatherCodes.put(86, "Heavy snow shower");
        weatherCodes.put(95, "Thunderstorm");
        weatherCodes.put(96, "Thunderstorm with slight hail");
        weatherCodes.put(99, "Thunderstorm with heavy hail");

        return weatherCodes.getOrDefault(code, "Unknown weather condition");
    }

}

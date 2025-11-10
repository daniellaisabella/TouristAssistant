package org.example.touristassistant.client;

import org.example.touristassistant.model.CountryData;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class RestCountriesClient {

    private final WebClient restCountriesWebClient;

    public RestCountriesClient(WebClient restCountriesWebClient) {
        this.restCountriesWebClient = restCountriesWebClient;
    }

    public CountryData getCountryData(String country) {
        Map[] response = restCountriesWebClient.get()
                .uri("/name/{country}?fields=name,capital,region,languages,currencies,latlng", country)
                .retrieve()
                .bodyToMono(Map[].class)
                .block();

        Map data = response[0];
        Map nameMap = (Map) data.get("name");
        Map languages = (Map) data.get("languages");
        Map currencies = (Map) data.get("currencies");

        return new CountryData(
                nameMap.get("common").toString(),
                ((List<String>) data.get("capital")).get(0),
                data.get("region").toString(),
                languages.values().iterator().next().toString(),
                currencies.keySet().iterator().next().toString(),
                ((List<Double>) data.get("latlng")).get(0),
                ((List<Double>) data.get("latlng")).get(1)
        );
    }

    public List<String> getAllCountryNames() {
        Map[] response = restCountriesWebClient.get()
                .uri("/all?fields=name")
                .retrieve()
                .bodyToMono(Map[].class)
                .block();

        return Arrays.stream(response)
                .map(data -> ((Map) data.get("name")).get("common").toString())
                .sorted((a, b) -> b.length() - a.length()) // længste først for substring matching
                .toList();
    }
}

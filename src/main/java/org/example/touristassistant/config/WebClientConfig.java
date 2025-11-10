package org.example.touristassistant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient restCountriesWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl("https://restcountries.com/v3.1")
                .build();
    }

    @Bean
    public WebClient weatherWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl("https://api.open-meteo.com/v1/forecast")
                .build();
    }

    @Bean
    public WebClient openAiWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl("https://api.groq.com/openai/v1")
                .build();
    }
}

package org.example.touristassistant.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class GroqClient {

    private final WebClient openAiWebClient;

    @Value("${openai.api.key}")
    private String apiKey;

    public GroqClient(WebClient openAiWebClient) {
        this.openAiWebClient = openAiWebClient;
    }

    public String askGroq(String prompt) {
        Map<String, Object> request = Map.of(
                "model", "llama-3.1-8b-instant",
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        Map response = openAiWebClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        List choices = (List) response.get("choices");
        Map message = (Map) ((Map) choices.get(0)).get("message");
        return message.get("content").toString();
    }
}

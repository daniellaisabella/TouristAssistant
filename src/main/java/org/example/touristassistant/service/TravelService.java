package org.example.touristassistant.service;

import jakarta.annotation.PostConstruct;
import org.example.touristassistant.client.GroqClient;
import org.example.touristassistant.client.RestCountriesClient;
import org.example.touristassistant.client.WeatherClient;
import org.example.touristassistant.model.CountryData;
import org.example.touristassistant.model.WeatherData;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TravelService {

    private final RestCountriesClient countriesClient;
    private final WeatherClient weatherClient;
    private final GroqClient groqClient;

    // Cache med alle landenes navne
    private List<String> countryNamesCache;

    private String chatHistory;


    public TravelService(RestCountriesClient countriesClient, WeatherClient weatherClient, GroqClient groqClient) {
        this.countriesClient = countriesClient;
        this.weatherClient = weatherClient;
        this.groqClient = groqClient;
    }

    @PostConstruct
    public void init() {
        // Hent alle lande ved opstart og gem i cache
        countryNamesCache = countriesClient.getAllCountryNames();
    }

    public String handleTravelQuery(String userMessage) {
        String prompt = "You are a research assistant and need to help the user with tourist and travel information, " +
                "keep the answers short and intelligent." +
                "Do not send chat history directly in Chat, but only use for replying requests. Only reply on tourist or travel relevant request. " +
                "You may include external links only if it really adds value to the user. Do not add links every time. If including a link, make sure it is a full URL starting with http:// or https://.";


        // 1. Udtræk landet fra brugerbesked vha. cache
        String countryName = detectCountry(userMessage);

        if (countryName != null) {
            CountryData countryData = countriesClient.getCountryData(countryName);
            WeatherData weatherData = weatherClient.getWeather(countryData.getLatitude(), countryData.getLongitude());

            prompt += "User question: " + userMessage + "\n";
            prompt += "Country data:\n";
            prompt += "- Name: " + countryData.getName() + "\n";
            prompt += "- Capital: " + countryData.getCapital() + "\n";
            prompt += "- Language: " + countryData.getLanguage() + "\n";
            prompt += "- Currency: " + countryData.getCurrency() + "\n";
            prompt += "- Current temperature: " + weatherData.getTemperature() + "°C\n";
            prompt += "- Weather condition: " + weatherData.getCondition() + "\n";

        } else {
            prompt += "User question: " + userMessage + "\n";
        }


        String reply = groqClient.askGroq("Chat history: " + chatHistory+ ". \nAnswer this prompt: " + prompt);
        chatHistory += prompt + reply;
        System.out.println(chatHistory);
        return reply;

    }



//    public String handleTravelQuery(String userMessage) {
//        // 1. Udtræk landet fra brugerbesked vha. cache
//        String countryName = detectCountry(userMessage);
//        if (countryName == null) {
//            return "Jeg kunne ikke finde et land i din besked. Prøv igen med et gyldigt land.";
//        }
//
//        // 2. Hent landefakta
//        CountryData countryData = countriesClient.getCountryData(countryName);
//
//        // 3. Hent vejr for hovedstad
//        WeatherData weatherData = weatherClient.getWeather(countryData.getLatitude(),countryData.getLongitude());
//
//        // 4. Lav prompt til Groq / ChatGPT
//        String prompt = String.format(
//                "Bruger vil rejse til %s.\n" +
//                        "Landefakta: Hovedstad: %s, Sprog: %s, Valuta: %s\n" +
//                        "Vejr: %.1f°C, %s\n" +
//                        "Lav et dansk svar med forslag til seværdigheder og tips.",
//                countryData.getName(),
//                countryData.getCapital(),
//                countryData.getLanguage(),
//                countryData.getCurrency(),
//                weatherData.getTemperature(),
//                weatherData.getCondition()
//        );
//
//        // 5. Send prompt til Groq / ChatGPT
//        String reply = groqClient.askGroq(prompt);
//        return reply;
//    }


    //Matcher brugerens besked med lande i cache

    private String detectCountry(String message) {
        String normalized = message.toLowerCase();
        for (String country : countryNamesCache) {
            if (normalized.contains(country.toLowerCase())) {
                return country;
            }
        }
        return null;
    }
}
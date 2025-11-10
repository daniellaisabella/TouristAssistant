package org.example.touristassistant.controller;

import org.example.touristassistant.service.TravelService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final TravelService travelService;

    public ChatController(TravelService travelService) {
        this.travelService = travelService;
    }


    @GetMapping("/hello")
    public String hello(){
        return "Hello world!";
    }

    @PostMapping
    public String chat(@RequestBody String request) {
        return travelService.handleTravelQuery(request);
    }
}
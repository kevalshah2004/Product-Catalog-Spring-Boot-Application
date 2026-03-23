package com.example.BackendProject.clients;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Component
public class RecommendationClient {

    private final RestTemplate restTemplate;

    public RecommendationClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<Long> getRecommendations(Long productId) {
        // ML-SERVICE is the name registered in Eureka
        String url = "http://ML-SERVICE/recommend/" + productId;
        return restTemplate.getForObject(url, List.class);
    }
}
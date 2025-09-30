package com.faunatracker.fauna.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.faunatracker.fauna.dto.INaturalistObservationDTO;

@Service
public class INaturalistService {

    private final WebClient webClient;

    public INaturalistService(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("https://api.inaturalist.org/v1").build();
    }

    public List<INaturalistObservationDTO> searchSimilarObservations(String speciesName) {
        Map<String, Object> response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/observations")
                        .queryParam("taxon_name", speciesName)
                        .queryParam("per_page", 10)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (response == null || !response.containsKey("results")) {
            return Collections.emptyList();
        }

        ObjectMapper mapper = new ObjectMapper();
        List<?> results = (List<?>) response.get("results");

        return results.stream()
                .map(item -> mapper.convertValue(item, INaturalistObservationDTO.class))
                .collect(Collectors.toList());
    }
}
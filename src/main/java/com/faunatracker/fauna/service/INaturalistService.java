package com.faunatracker.fauna.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.faunatracker.fauna.dto.INaturalistObservationDTO;

@Service
public class INaturalistService {

    private final RestTemplate restTemplate;

    public INaturalistService() {
        this.restTemplate = new RestTemplate();
    }

    public List<INaturalistObservationDTO> searchSimilarObservations(String speciesName) {
        String url = String.format("https://api.inaturalist.org/v1/observations?photos=true&taxon_name=%s&order=desc&order_by=created_at&per_page=10", speciesName);
        System.out.println("Fetching from URL: " + url); // Debug log
        
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Map<String, Object> body = response.getBody();
        if (body == null || !body.containsKey("results")) {
            return Collections.emptyList();
        }

        ObjectMapper mapper = new ObjectMapper();
        List<?> results = (List<?>) body.get("results");
        System.out.println("First result raw data: " + (results.isEmpty() ? "N/A" : results.get(0).toString())); // Debug log

        return results.stream()
                .map(item -> mapper.convertValue(item, INaturalistObservationDTO.class))
                .collect(Collectors.toList());
    }
}

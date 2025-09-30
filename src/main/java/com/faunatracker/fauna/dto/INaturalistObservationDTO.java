package com.faunatracker.fauna.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class INaturalistObservationDTO {
    private Long id;
    private String species_guess;
    private String description;
    private String observed_on;
    private GeoJson geojson;
    private DefaultPhoto default_photo;

    @Getter @Setter
    public static class GeoJson {
        private String type;
        private List<Double> coordinates;
    }

    @Getter @Setter
    public static class DefaultPhoto {
        private String medium_url;
    }
}
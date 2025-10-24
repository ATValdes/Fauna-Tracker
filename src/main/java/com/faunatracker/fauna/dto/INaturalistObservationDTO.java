package com.faunatracker.fauna.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class INaturalistObservationDTO {
    private Long id;
    private String species_guess;
    private Taxon taxon;
    private String description;
    private String observed_on;
    private GeoJson geojson;
    private List<INaturalistPhoto> photos;

    @Getter @Setter
    public static class GeoJson {
        private String type;
        private List<Double> coordinates;
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DefaultPhoto {
        private String medium_url;
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Taxon {
        private String name;
        private String preferred_common_name;
        private DefaultPhoto default_photo;
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class INaturalistPhoto {
        private String url;
    }
}
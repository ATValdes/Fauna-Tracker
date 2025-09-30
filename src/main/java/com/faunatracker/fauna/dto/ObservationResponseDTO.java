package com.faunatracker.fauna.dto;

import java.time.LocalDate;
import java.util.List;

import com.faunatracker.fauna.model.ObservationImage;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ObservationResponseDTO {
    private Long id;
    private String species;
    private String notes;
    private Double latitude;
    private Double longitude;
    private LocalDate observedAt;
    private String username;
    private Boolean isPublic;
    private List<ObservationImage> images;

}

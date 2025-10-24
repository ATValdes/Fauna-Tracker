package com.faunatracker.fauna.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ObservationRequestDTO {

    @NotBlank(message = "Species is mandatory")
    private String species;

    @Nullable
    private String notes;

    @NotBlank(message = "Latitude is mandatory")
    private Double latitude;

    @NotBlank(message = "Longitude is mandatory")
    private Double longitude;

    @Nullable
    private String observedAt;

    @Nullable
    private Boolean isPublic;
}
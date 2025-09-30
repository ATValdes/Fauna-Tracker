package com.faunatracker.fauna.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.faunatracker.fauna.dto.ObservationRequestDTO;
import com.faunatracker.fauna.dto.ObservationResponseDTO;
import com.faunatracker.fauna.model.Observation;


@Mapper(componentModel = "spring")
public interface ObservationMapper {

    @Mapping(target = "username", source = "user.username")
    ObservationResponseDTO toDto(Observation observation);

    @Mapping(target = "user", ignore = true) // It is set separately
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    Observation toEntity(ObservationRequestDTO dto);
}

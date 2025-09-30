package com.faunatracker.fauna.mapper;

import com.faunatracker.fauna.dto.ObservationRequestDTO;
import com.faunatracker.fauna.dto.ObservationResponseDTO;
import com.faunatracker.fauna.model.Observation;
import com.faunatracker.fauna.model.ObservationImage;
import com.faunatracker.fauna.model.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-30T01:25:33-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class ObservationMapperImpl implements ObservationMapper {

    @Override
    public ObservationResponseDTO toDto(Observation observation) {
        if ( observation == null ) {
            return null;
        }

        ObservationResponseDTO observationResponseDTO = new ObservationResponseDTO();

        observationResponseDTO.setUsername( observationUserUsername( observation ) );
        observationResponseDTO.setId( observation.getId() );
        observationResponseDTO.setSpecies( observation.getSpecies() );
        observationResponseDTO.setNotes( observation.getNotes() );
        observationResponseDTO.setLatitude( observation.getLatitude() );
        observationResponseDTO.setLongitude( observation.getLongitude() );
        observationResponseDTO.setObservedAt( observation.getObservedAt() );
        observationResponseDTO.setIsPublic( observation.getIsPublic() );
        List<ObservationImage> list = observation.getImages();
        if ( list != null ) {
            observationResponseDTO.setImages( new ArrayList<ObservationImage>( list ) );
        }

        return observationResponseDTO;
    }

    @Override
    public Observation toEntity(ObservationRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Observation observation = new Observation();

        observation.setSpecies( dto.getSpecies() );
        observation.setNotes( dto.getNotes() );
        if ( dto.getLatitude() != null ) {
            observation.setLatitude( Double.parseDouble( dto.getLatitude() ) );
        }
        if ( dto.getLongitude() != null ) {
            observation.setLongitude( Double.parseDouble( dto.getLongitude() ) );
        }
        if ( dto.getObservedAt() != null ) {
            observation.setObservedAt( LocalDate.parse( dto.getObservedAt() ) );
        }
        observation.setIsPublic( dto.getIsPublic() );

        return observation;
    }

    private String observationUserUsername(Observation observation) {
        if ( observation == null ) {
            return null;
        }
        User user = observation.getUser();
        if ( user == null ) {
            return null;
        }
        String username = user.getUsername();
        if ( username == null ) {
            return null;
        }
        return username;
    }
}

package com.faunatracker.fauna.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.faunatracker.fauna.dto.INaturalistObservationDTO;
import com.faunatracker.fauna.dto.ObservationRequestDTO;
import com.faunatracker.fauna.dto.ObservationResponseDTO;
import com.faunatracker.fauna.exception.ResourceNotFoundException;
import com.faunatracker.fauna.mapper.ObservationMapper;
import com.faunatracker.fauna.model.Observation;
import com.faunatracker.fauna.model.ObservationImage;
import com.faunatracker.fauna.model.User;
import com.faunatracker.fauna.repository.ObservationImageRepository;
import com.faunatracker.fauna.repository.ObservationRepository;
import com.faunatracker.fauna.repository.UserRepository;
import static com.faunatracker.fauna.specification.ObservationSpecification.belongsToUserOrPublic;
import static com.faunatracker.fauna.specification.ObservationSpecification.dateBetween;
import static com.faunatracker.fauna.specification.ObservationSpecification.speciesContains;


/**
 * Service class for managing observations.
 * This class provides methods to interact with the ObservationRepository.
 */
@Service
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final ObservationMapper observationMapper;
    private final UserRepository userRepository;
    private final ObservationImageRepository observationImageRepository;
    private final ObservationImageService observationImageService;
    private final INaturalistService iNaturalistService;

    public ObservationService(ObservationRepository observationRepository, ObservationMapper observationMapper, UserRepository userRepository, ObservationImageRepository observationImageRepository, ObservationImageService observationImageService, INaturalistService iNaturalistService) {
        this.observationRepository = observationRepository;
        this.observationMapper = observationMapper;
        this.userRepository = userRepository;
        this.observationImageRepository = observationImageRepository;
        this.observationImageService = observationImageService;
        this.iNaturalistService = iNaturalistService;
    }

    public Page<ObservationResponseDTO> getAllObservations(Pageable pageable, Boolean isAdmin, Long userId) {
        Page<Observation> observations;

        if (isAdmin) {
            observations = observationRepository.findAll(pageable);
        } else {
            observations = observationRepository.findByIsPublicTrueOrUserId(userId, pageable);
        }
        return observations.map(observationMapper::toDto);
    }

    public ObservationResponseDTO saveObservation(ObservationRequestDTO requestDto, List<MultipartFile> images) throws IOException {
        //Set the user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Observation observation = observationMapper.toEntity(requestDto);
        observation.setUser(user);
        Observation savedObservation = observationRepository.save(observation);
        
        List<ObservationImage> observationImages = new ArrayList<>();
        for (MultipartFile file : images) {
            String fileName = observationImageService.storeImage(file);
            
            ObservationImage obsImage = new ObservationImage();
            obsImage.setImageUrl("/uploads/" + fileName);
            obsImage.setObservation(savedObservation);
            observationImages.add(obsImage);
        }
        
        observationImageRepository.saveAll(observationImages);
        return observationMapper.toDto(savedObservation);
    }

    public ObservationResponseDTO getObservationById(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        return observationRepository.findByIdAndIsPublicTrueOrUserId(id, user.getId())
            .map(observationMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("Observation with id " + id + " not found"));

    }

    public void deleteObservation(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!observationRepository.existsByIdAndUserId(id, user.getId())) {
            throw new ResourceNotFoundException("Observation with id " + id + " not found");
        }
        observationRepository.deleteById(id);
    }

    public Page<ObservationResponseDTO> search(String species, LocalDate from, LocalDate to, Pageable pageable, Boolean isAdmin, Long userId) {

        Specification<Observation> spec;
        if (isAdmin) {
            // Admin can see all
            spec = speciesContains(species)   // si species es null → ignora
            .and(dateBetween(from, to));        // si from o to es null → ignora
        }
        else {
            // only public or own
            spec = speciesContains(species)   // si species es null → ignora
            .and(dateBetween(from, to))        // si from o to es null → ignora
            .and(belongsToUserOrPublic(userId)); // only public or own
        }

        Page<Observation> observations = observationRepository.findAll(spec, pageable);
        return observations.map(observationMapper::toDto);
    }

    public List<ObservationResponseDTO> findSimilarObservations(Long id) {
        Observation observation = observationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Observation with id " + id + " not found"));

        List<INaturalistObservationDTO> result = iNaturalistService.searchSimilarObservations(observation.getSpecies());
        if (result == null) {
            return Collections.emptyList();
        }

        return result.stream().map(obs -> {
            ObservationResponseDTO dto = new ObservationResponseDTO();
            dto.setId(obs.getId());
            dto.setSpecies(obs.getSpecies_guess());
            dto.setNotes(obs.getDescription());
            dto.setLatitude(obs.getGeojson().getCoordinates().get(1));
            dto.setLongitude(obs.getGeojson().getCoordinates().get(0));
            dto.setObservedAt(obs.getObserved_on() != null ? LocalDate.parse(obs.getObserved_on()) : null);
            dto.setUsername("Unknown");
            dto.setIsPublic(true);
            dto.setImages(obs.getDefault_photo() != null ? List.of(obs.getDefault_photo()).stream().map(photo -> {
                ObservationImage img = new ObservationImage();
                img.setImageUrl(photo.getMedium_url());
                return img;
            }).toList() : Collections.emptyList());
            return dto;
        }).toList();

    }
}
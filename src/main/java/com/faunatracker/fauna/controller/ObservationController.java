package com.faunatracker.fauna.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.faunatracker.fauna.dto.ObservationRequestDTO;
import com.faunatracker.fauna.dto.ObservationResponseDTO;
import com.faunatracker.fauna.model.User;
import com.faunatracker.fauna.repository.UserRepository;
import com.faunatracker.fauna.service.ObservationService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/observations")
class ObservationController {

    private final UserRepository userRepository;
    private final ObservationService observationService;

    public ObservationController(ObservationService observationService, UserRepository userRepository) {
        this.observationService = observationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Page<ObservationResponseDTO> getAll(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        return observationService.getAllObservations(pageable, isAdmin, user.getId());
    }

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ObservationResponseDTO create(@Valid @RequestBody ObservationRequestDTO requestDto, @RequestPart("images") List<MultipartFile> images) throws IOException {
        return observationService.saveObservation(requestDto, images);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ObservationResponseDTO> getById(@PathVariable Long id) {
        ObservationResponseDTO observation = observationService.getObservationById(id);
        return ResponseEntity.ok(observation);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        observationService.deleteObservation(id);
        return ResponseEntity.noContent().build(); //204
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ObservationResponseDTO>> searchObservations(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable
    ) {

        String username = userDetails.getUsername();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        Long userId = user.getId();
        return ResponseEntity.ok(observationService.search(species, from, to, pageable, isAdmin, userId));
    }

    @GetMapping("/{id}/similar")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<ObservationResponseDTO>> getSimilarObservations(@PathVariable Long id) {
        List<ObservationResponseDTO> similar = observationService.findSimilarObservations(id);
        return ResponseEntity.ok(similar);
    }

}
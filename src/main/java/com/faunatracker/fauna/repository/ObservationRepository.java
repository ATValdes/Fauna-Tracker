package com.faunatracker.fauna.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import com.faunatracker.fauna.model.Observation;

/**
 * Repository interface for managing Observation entities.
 * This interface extends JpaRepository to provide CRUD operations.
 */
public interface ObservationRepository extends JpaRepository<Observation, Long> {
    Page<Observation> findByIsPublicTrueOrUserId(Long userId, Pageable pageable);
    Optional<Observation> findByIdAndIsPublicTrueOrUserId(Long id, Long userId);
    Boolean existsByIdAndUserId(Long id, Long userId);
    Page<Observation> findAll(Specification<Observation> spec, Pageable pageable);
}

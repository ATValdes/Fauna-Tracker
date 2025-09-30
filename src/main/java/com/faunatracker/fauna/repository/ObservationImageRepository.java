package com.faunatracker.fauna.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.faunatracker.fauna.model.ObservationImage;

@Repository
public interface ObservationImageRepository extends JpaRepository<ObservationImage, Long> {
    List<ObservationImage> findByObservationId(Long observationId);
}
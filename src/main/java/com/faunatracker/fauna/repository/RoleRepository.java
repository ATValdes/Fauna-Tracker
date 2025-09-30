package com.faunatracker.fauna.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.faunatracker.fauna.model.Role;

/**
 * Repository interface for managing Role entities.
 * This interface extends JpaRepository to provide CRUD operations.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}

package com.faunatracker.fauna.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.faunatracker.fauna.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // This interface will inherit CRUD operations from JpaRepository
    // Additional query methods can be defined here if needed
    Optional<User> findByUsername(String username); 
}

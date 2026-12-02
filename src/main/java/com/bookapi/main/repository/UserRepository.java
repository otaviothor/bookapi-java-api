package com.bookapi.main.repository;

import com.bookapi.main.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Provides database queries for reader accounts. */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a reader by an exact email match. */
    Optional<User> findByEmail(String email);

    /** Finds a reader without regard to email letter case. */
    Optional<User> findByEmailIgnoreCase(String email);

    /** Checks whether an exact email address is already registered. */
    boolean existsByEmail(String email);

    /** Checks for an existing account without regard to email letter case. */
    boolean existsByEmailIgnoreCase(String email);
}

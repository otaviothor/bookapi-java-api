package com.bookapi.main.repository;

import com.bookapi.main.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Provides database queries for reader accounts. */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a reader by an exact email match. */
    Optional<User> findByEmail(String email);

    /** Finds a reader without regard to email letter case. */
    Optional<User> findByEmailIgnoreCase(String email);

    /** Checks for an existing account without regard to email letter case. */
    boolean existsByEmailIgnoreCase(String email);

    /** Searches reader display names without returning private account fields. */
    Page<User> findByNameContainingIgnoreCaseAndIdNot(String name, Long excludedId, Pageable pageable);
}

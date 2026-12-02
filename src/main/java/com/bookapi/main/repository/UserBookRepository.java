package com.bookapi.main.repository;

import com.bookapi.main.entity.UserBook;
import com.bookapi.main.enums.ReadingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Provides database queries for readers' personal shelf entries. */
public interface UserBookRepository extends JpaRepository<UserBook, Long> {

    /** Finds the shelf entry for a specific reader and book pair. */
    Optional<UserBook> findByUser_IdAndBook_Id(Long userId, Long bookId);

    /** Returns one page of entries belonging to a reader. */
    Page<UserBook> findByUser_Id(Long userId, Pageable pageable);

    /** Returns one page of a reader's entries filtered by reading status. */
    Page<UserBook> findByUser_IdAndStatus(Long userId, ReadingStatus status, Pageable pageable);
}

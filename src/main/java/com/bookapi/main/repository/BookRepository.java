package com.bookapi.main.repository;

import com.bookapi.main.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Provides database queries for catalog books. */
public interface BookRepository extends JpaRepository<Book, Long> {

    /** Finds normalized title and author duplicates without regard to case. */
    boolean existsByTitleIgnoreCaseAndAuthorIgnoreCase(String title, String author);

    /** Searches titles and authors case-insensitively and returns one page of matches. */
    Page<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title,
            String author,
            Pageable pageable
    );
}

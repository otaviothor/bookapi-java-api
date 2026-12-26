package com.bookapi.main.service;

import com.bookapi.main.dto.book.BookCreateDto;
import com.bookapi.main.dto.book.BookResponseDto;
import com.bookapi.main.entity.Book;
import com.bookapi.main.mapper.BookMapper;
import com.bookapi.main.repository.BookRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

/** Implements catalog creation, duplicate checks, and paginated book search. */
@Service
public class BookService {

    private final BookRepository books;
    private final BookMapper mapper;

    public BookService(BookRepository books, BookMapper mapper) {
        this.books = books;
        this.mapper = mapper;
    }

    @Transactional
    public BookResponseDto create(BookCreateDto request) {
        String title = request.title().trim();
        String author = request.author().trim();
        if (books.existsByTitleIgnoreCaseAndAuthorIgnoreCase(title, author)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A matching book already exists");
        }

        Book book = Book.create(
                title,
                author,
                normalizeOptional(request.description()),
                normalizeOptional(request.coverImageUrl())
        );
        try {
            return mapper.toResponseDto(books.saveAndFlush(book));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A matching book already exists");
        }
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDto> search(String query, int page, int size, String sort, String direction) {
        Pageable pageable = PageRequests.create(
                page,
                size,
                sort,
                direction,
                Set.of("title", "author", "createdAt")
        );
        Page<Book> results = query == null || query.isBlank()
                ? books.findAll(pageable)
                : books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                        query.trim(),
                        query.trim(),
                        pageable
                );
        return results.map(mapper::toResponseDto);
    }

    @Transactional(readOnly = true)
    public BookResponseDto get(Long bookId) {
        return books.findById(bookId)
                .map(mapper::toResponseDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

package com.bookapi.main.service;

import com.bookapi.main.dto.userbook.UserBookCreateDto;
import com.bookapi.main.dto.userbook.UserBookResponseDto;
import com.bookapi.main.dto.userbook.UserBookUpdateDto;
import com.bookapi.main.entity.Book;
import com.bookapi.main.entity.User;
import com.bookapi.main.entity.UserBook;
import com.bookapi.main.enums.ReadingStatus;
import com.bookapi.main.mapper.UserBookMapper;
import com.bookapi.main.repository.BookRepository;
import com.bookapi.main.repository.UserBookRepository;
import com.bookapi.main.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

/** Enforces shelf ownership, visibility, and reading status workflows. */
@Service
public class ShelfService {

    private final UserBookRepository shelf;
    private final UserRepository users;
    private final BookRepository books;
    private final UserBookMapper mapper;

    public ShelfService(UserBookRepository shelf, UserRepository users, BookRepository books, UserBookMapper mapper) {
        this.shelf = shelf;
        this.users = users;
        this.books = books;
        this.mapper = mapper;
    }

    @Transactional
    public UserBookResponseDto add(Long userId, UserBookCreateDto request) {
        User user = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Book book = books.findById(request.bookId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        if (shelf.findByUser_IdAndBook_Id(userId, book.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is already on this shelf");
        }
        try {
            UserBook entry = UserBook.create(user, book, request.status(), request.visibility());
            return mapper.toResponseDto(shelf.saveAndFlush(entry));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is already on this shelf");
        }
    }

    @Transactional(readOnly = true)
    public Page<UserBookResponseDto> list(
            Long readerId,
            Long ownerId,
            ReadingStatus status,
            int page,
            int size,
            String sort,
            String direction
    ) {
        requireUser(ownerId);
        Pageable pageable = PageRequests.create(
                page,
                size,
                sort,
                direction,
                Set.of("createdAt", "updatedAt", "status")
        );
        return shelf.findVisibleShelf(readerId, ownerId, status, pageable).map(mapper::toResponseDto);
    }

    @Transactional
    public UserBookResponseDto update(Long userId, Long entryId, UserBookUpdateDto request) {
        UserBook entry = ownedEntry(userId, entryId);
        if (request.status() == null && request.visibility() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a status or visibility to update");
        }
        entry.update(request.status(), request.visibility());
        return mapper.toResponseDto(shelf.saveAndFlush(entry));
    }

    @Transactional
    public void remove(Long userId, Long entryId) {
        shelf.delete(ownedEntry(userId, entryId));
        shelf.flush();
    }

    public UserBook ownedEntry(Long userId, Long entryId) {
        return shelf.findById(entryId)
                .filter(entry -> entry.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shelf entry not found"));
    }

    private void requireUser(Long userId) {
        if (!users.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }
}

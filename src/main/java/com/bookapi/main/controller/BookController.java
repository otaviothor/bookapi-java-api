package com.bookapi.main.controller;

import com.bookapi.main.dto.book.BookCreateDto;
import com.bookapi.main.dto.book.BookResponseDto;
import com.bookapi.main.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Provides authenticated catalog search and book creation. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
@SecurityRequirement(name = "bearerAuth")
public class BookController {

    private final BookService books;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a book", description = "Adds a book unless its normalized title and author already exist.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created"),
            @ApiResponse(responseCode = "400", description = "Invalid book details"),
            @ApiResponse(responseCode = "409", description = "Duplicate book")
    })
    public BookResponseDto create(@Valid @RequestBody BookCreateDto request) {
        return books.create(request);
    }

    @GetMapping
    @Operation(summary = "Search books", description = "Searches titles and authors. Results are paginated and sortable.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort options")
    })
    public Page<BookResponseDto> search(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "title") String sort,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return books.search(query, page, size, sort, direction);
    }

    @GetMapping("/{bookId}")
    @Operation(summary = "Get a book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book returned"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    public BookResponseDto get(@PathVariable Long bookId) {
        return books.get(bookId);
    }
}

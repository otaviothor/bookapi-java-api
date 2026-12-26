package com.bookapi.main.controller;

import com.bookapi.main.dto.userbook.UserBookCreateDto;
import com.bookapi.main.dto.userbook.UserBookResponseDto;
import com.bookapi.main.dto.userbook.UserBookUpdateDto;
import com.bookapi.main.enums.ReadingStatus;
import com.bookapi.main.service.ShelfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Manages the authenticated reader's shelf and visible reader shelves. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class ShelfController {

    private final ShelfService shelves;

    @PostMapping("/users/me/shelf")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a book to my shelf")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book added to shelf"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "Book is already on shelf")
    })
    public UserBookResponseDto add(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserBookCreateDto request
    ) {
        return shelves.add(userId(jwt), request);
    }

    @GetMapping({"/users/me/shelf", "/users/{userId}/shelf"})
    @Operation(summary = "List a reader's visible shelf")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shelf page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid page or sort options"),
            @ApiResponse(responseCode = "404", description = "Reader not found")
    })
    public Page<UserBookResponseDto> list(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable(required = false) Long userId,
            @RequestParam(required = false) ReadingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt") String sort,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        long ownerId = userId == null ? userId(jwt) : userId;
        return shelves.list(userId(jwt), ownerId, status, page, size, sort, direction);
    }

    @PatchMapping("/users/me/shelf/{entryId}")
    @Operation(summary = "Update a shelf entry", description = "Updates its reading status and/or visibility.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Shelf entry updated"),
            @ApiResponse(responseCode = "400", description = "No update fields supplied"),
            @ApiResponse(responseCode = "404", description = "Shelf entry not found")
    })
    public UserBookResponseDto update(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long entryId,
            @RequestBody UserBookUpdateDto request
    ) {
        return shelves.update(userId(jwt), entryId, request);
    }

    @DeleteMapping("/users/me/shelf/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a shelf entry")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Shelf entry removed"),
            @ApiResponse(responseCode = "404", description = "Shelf entry not found")
    })
    public void remove(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long entryId
    ) {
        shelves.remove(userId(jwt), entryId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}

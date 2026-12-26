package com.bookapi.main.dto.userbook;

import com.bookapi.main.enums.ReadingStatus;
import com.bookapi.main.enums.ShelfVisibility;

import java.time.Instant;

/** Shelf entry details returned by the API. */
public record UserBookResponseDto(
        Long id,
        Long userId,
        Long bookId,
        ReadingStatus status,
        ShelfVisibility visibility,
        Instant createdAt,
        Instant updatedAt
) {
}

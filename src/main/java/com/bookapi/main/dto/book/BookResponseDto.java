package com.bookapi.main.dto.book;

import java.time.Instant;

/** Book details returned to API clients. */
public record BookResponseDto(
        Long id,
        String title,
        String author,
        String description,
        String coverImageUrl,
        Instant createdAt,
        Instant updatedAt
) {
}

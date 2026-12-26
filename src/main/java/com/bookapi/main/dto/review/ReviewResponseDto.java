package com.bookapi.main.dto.review;

import java.time.Instant;

/** Review details returned by the API. */
public record ReviewResponseDto(
        Long id,
        Long userBookId,
        Short rating,
        String content,
        Instant createdAt,
        Instant updatedAt
) {
}

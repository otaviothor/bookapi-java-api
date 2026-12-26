package com.bookapi.main.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** Optional rating and written review for a book on a reader's shelf. */
public record ReviewRequest(
        @Min(1) @Max(5) Short rating,
        @Size(max = 5000) String content
) {
}

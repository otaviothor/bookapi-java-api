package com.bookapi.main.dto.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Validated fields accepted when creating a book. */
public record BookCreateDto(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String author,
        @Size(max = 5000) String description,
        @Size(max = 2048) String coverImageUrl
) {
}

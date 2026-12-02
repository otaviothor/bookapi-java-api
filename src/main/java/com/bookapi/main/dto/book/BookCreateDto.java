package com.bookapi.main.dto.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Validated fields accepted when creating a book. */
@NoArgsConstructor
@Getter
@Setter
public class BookCreateDto {

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotBlank
    @Size(max = 255)
    private String author;

    private String description;

    private String coverImageUrl;
}

package com.bookapi.main.dto.userbook;

import com.bookapi.main.enums.ReadingStatus;
import com.bookapi.main.enums.ShelfVisibility;
import jakarta.validation.constraints.NotNull;

/** Input for adding a book to a reader's shelf with an optional initial status. */
public record UserBookCreateDto(
        @NotNull Long bookId,
        ReadingStatus status,
        ShelfVisibility visibility
) {
    public UserBookCreateDto {
        if (status == null) {
            status = ReadingStatus.WANT_TO_READ;
        }
        if (visibility == null) {
            visibility = ShelfVisibility.PRIVATE;
        }
    }
}

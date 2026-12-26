package com.bookapi.main.dto.userbook;

import com.bookapi.main.enums.ReadingStatus;
import com.bookapi.main.enums.ShelfVisibility;

/** Optional changes to a shelf entry's reading status and audience. */
public record UserBookUpdateDto(ReadingStatus status, ShelfVisibility visibility) {
}

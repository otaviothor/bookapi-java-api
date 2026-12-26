package com.bookapi.main.mapper;

import com.bookapi.main.dto.book.BookResponseDto;
import com.bookapi.main.entity.Book;
import org.mapstruct.Mapper;

/** Converts catalog book entities into API response DTOs. */
@Mapper(componentModel = "spring")
public interface BookMapper {

    /** Maps a book to the response shape. */
    BookResponseDto toResponseDto(Book book);
}

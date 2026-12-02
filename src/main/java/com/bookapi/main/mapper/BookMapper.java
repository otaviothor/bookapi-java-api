package com.bookapi.main.mapper;

import com.bookapi.main.dto.book.BookResponseDto;
import com.bookapi.main.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Converts catalog book entities into API response DTOs. */
@Mapper(componentModel = "spring")
public interface BookMapper {

    /** Maps a book and its creator identifier to the response shape. */
    @Mapping(target = "createdById", source = "createdBy.id")
    BookResponseDto toResponseDto(Book book);
}

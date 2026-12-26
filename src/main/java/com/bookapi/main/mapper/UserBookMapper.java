package com.bookapi.main.mapper;

import com.bookapi.main.dto.userbook.UserBookResponseDto;
import com.bookapi.main.entity.UserBook;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Converts personal shelf entry entities into API response DTOs. */
@Mapper(componentModel = "spring")
public interface UserBookMapper {

    /** Maps a shelf entry and its related entity IDs into a response. */
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "visibility", source = "visibility")
    UserBookResponseDto toResponseDto(UserBook userBook);
}

package com.bookapi.main.mapper;

import com.bookapi.main.dto.comment.CommentResponseDto;
import com.bookapi.main.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Converts comment entities into API response DTOs. */
@Mapper(componentModel = "spring")
public interface CommentMapper {

    /** Maps a comment and its shelf-entry and author IDs into a response. */
    @Mapping(target = "userBookId", source = "userBook.id")
    @Mapping(target = "authorId", source = "author.id")
    CommentResponseDto toResponseDto(Comment comment);
}

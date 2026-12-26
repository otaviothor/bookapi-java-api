package com.bookapi.main.mapper;

import com.bookapi.main.dto.review.ReviewResponseDto;
import com.bookapi.main.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Converts reviews into safe API response DTOs. */
@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "userBookId", source = "userBook.id")
    ReviewResponseDto toResponseDto(Review review);
}

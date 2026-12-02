package com.bookapi.main.mapper;

import com.bookapi.main.dto.friendship.FriendshipResponseDto;
import com.bookapi.main.entity.Friendship;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Converts friendship entities into API response DTOs. */
@Mapper(componentModel = "spring")
public interface FriendshipMapper {

    /** Maps the friendship and both participant IDs into a response. */
    @Mapping(target = "requesterId", source = "requester.id")
    @Mapping(target = "addresseeId", source = "addressee.id")
    FriendshipResponseDto toResponseDto(Friendship friendship);
}

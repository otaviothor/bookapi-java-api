package com.bookapi.main.dto.friendship;

/** Accepted friend details, including the relationship ID used to remove it. */
public record FriendResponseDto(
        Long friendshipId,
        Long id,
        String name
) {
}

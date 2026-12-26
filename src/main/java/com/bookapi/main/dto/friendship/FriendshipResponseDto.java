package com.bookapi.main.dto.friendship;

import com.bookapi.main.enums.FriendshipStatus;

import java.time.Instant;

/** Friendship request details and lifecycle state returned by the API. */
public record FriendshipResponseDto(
        Long id,
        Long requesterId,
        String requesterName,
        Long addresseeId,
        String addresseeName,
        FriendshipStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}

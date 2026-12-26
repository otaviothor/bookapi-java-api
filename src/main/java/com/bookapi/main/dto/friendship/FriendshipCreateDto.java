package com.bookapi.main.dto.friendship;

import jakarta.validation.constraints.NotNull;

/** Input identifying the recipient of a new friendship request. */
public record FriendshipCreateDto(@NotNull Long addresseeId) {
}

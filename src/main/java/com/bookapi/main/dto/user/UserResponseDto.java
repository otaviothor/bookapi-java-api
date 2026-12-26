package com.bookapi.main.dto.user;

import com.bookapi.main.enums.UserRole;

import java.time.Instant;

/** Public reader profile returned by the API without credential fields. */
public record UserResponseDto(
        Long id,
        String name,
        String email,
        UserRole role,
        Instant createdAt,
        Instant updatedAt
) {
}

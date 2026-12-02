package com.bookapi.main.dto.auth;

import com.bookapi.main.dto.user.UserResponseDto;

/**
 * Authentication result containing a bearer token, lifetime, and safe profile.
 *
 * @param accessToken signed token to send in the Authorization header
 * @param tokenType token scheme expected by protected API requests
 * @param expiresIn token lifetime in seconds
 * @param user authenticated user's public profile
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponseDto user
) {
}

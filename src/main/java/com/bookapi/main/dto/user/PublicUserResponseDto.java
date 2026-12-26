package com.bookapi.main.dto.user;

/** Minimal reader directory result; private account fields are never included. */
public record PublicUserResponseDto(Long id, String name) {
}

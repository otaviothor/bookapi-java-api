package com.bookapi.main.controller;

import com.bookapi.main.dto.auth.PasswordChangeRequest;
import com.bookapi.main.dto.user.UserResponseDto;
import com.bookapi.main.dto.user.UserUpdateDto;
import com.bookapi.main.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implements authenticated reader profile endpoints.
 */
@RestController
@RequiredArgsConstructor
public class UserControllerImpl implements UserController {

    private final AuthService authService;

    /**
     * Resolves and returns the profile identified by the verified JWT.
     */
    @Override
    public UserResponseDto currentUser(Jwt jwt) {
        return authService.getCurrentUser(Long.valueOf(jwt.getSubject()));
    }

    /**
     * Updates the profile identified by the verified JWT.
     */
    @Override
    public UserResponseDto updateCurrentUser(Jwt jwt, UserUpdateDto request) {
        return authService.updateCurrentUser(Long.valueOf(jwt.getSubject()), request);
    }

    /**
     * Changes the password for the profile identified by the verified JWT.
     */
    @Override
    public void changeCurrentPassword(Jwt jwt, PasswordChangeRequest request) {
        authService.changeCurrentPassword(Long.valueOf(jwt.getSubject()), request);
    }
}

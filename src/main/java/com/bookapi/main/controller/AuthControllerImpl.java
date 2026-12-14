package com.bookapi.main.controller;

import com.bookapi.main.dto.auth.AuthResponse;
import com.bookapi.main.dto.auth.LoginRequest;
import com.bookapi.main.dto.user.UserCreateDto;
import com.bookapi.main.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implements the public reader authentication API.
 */
@RestController
@RequiredArgsConstructor
public class AuthControllerImpl implements AuthController {

    private final AuthService authService;

    /**
     * Delegates registration and login workflows to the authentication service.
     */
    @Override
    public AuthResponse register(UserCreateDto request) {
        return authService.register(request);
    }

    /**
     * Delegates credential verification and token creation to the authentication service.
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        return authService.login(request);
    }
}

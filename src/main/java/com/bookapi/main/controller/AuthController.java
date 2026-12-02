package com.bookapi.main.controller;

import com.bookapi.main.dto.auth.AuthResponse;
import com.bookapi.main.dto.auth.LoginRequest;
import com.bookapi.main.dto.user.UserCreateDto;
import com.bookapi.main.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Exposes public endpoints for reader registration and login. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /** Creates the controller with the authentication workflow service. */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Registers a reader and returns an access token with safe user details. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody UserCreateDto request) {
        return authService.register(request);
    }

    /** Authenticates credentials and returns a fresh access token. */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}

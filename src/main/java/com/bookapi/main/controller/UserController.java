package com.bookapi.main.controller;

import com.bookapi.main.dto.user.UserResponseDto;
import com.bookapi.main.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes authenticated reader profile endpoints. */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;

    /** Creates the controller with the account lookup service. */
    public UserController(AuthService authService) {
        this.authService = authService;
    }

    /** Returns the profile belonging to the authenticated token subject. */
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public UserResponseDto currentUser(@AuthenticationPrincipal Jwt jwt) {
        return authService.getCurrentUser(Long.valueOf(jwt.getSubject()));
    }
}

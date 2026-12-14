package com.bookapi.main.controller;

import com.bookapi.main.dto.auth.AuthResponse;
import com.bookapi.main.dto.auth.LoginRequest;
import com.bookapi.main.dto.user.UserCreateDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Declares the public reader registration and login API.
 */
@RequestMapping("/api/auth")
public interface AuthController {

    /**
     * Registers a reader and returns an access token with safe user details.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Register a reader",
            description = "Creates a reader account and returns a signed access token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Reader registered successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
                                      "tokenType": "Bearer",
                                      "expiresIn": 3600,
                                      "user": {
                                        "id": 1,
                                        "name": "Peter Jackson",
                                        "email": "peter@example.com",
                                        "role": "MEMBER"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid registration data",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "Invalid request",
                                      "status": 400,
                                      "detail": "Request validation failed",
                                      "errors": {
                                        "email": "Email must be valid",
                                        "password": "Password must be between 8 and 72 characters"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "409", description = "Email address is already in use"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    AuthResponse register(@Valid @RequestBody UserCreateDto request);

    /**
     * Authenticates credentials and returns a fresh access token.
     */
    @PostMapping("/login")
    @Operation(
            summary = "Authenticate a reader",
            description = "Verifies email and password credentials and returns a signed access token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Authentication succeeded",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid login data",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "Invalid request",
                                      "status": 400,
                                      "detail": "Request validation failed",
                                      "errors": {
                                        "email": "Email must be valid"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid email or password",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "401 UNAUTHORIZED",
                                      "status": 401,
                                      "detail": "Invalid credentials"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    AuthResponse login(@Valid @RequestBody LoginRequest request);
}

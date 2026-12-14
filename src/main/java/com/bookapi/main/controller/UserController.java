package com.bookapi.main.controller;

import com.bookapi.main.dto.auth.PasswordChangeRequest;
import com.bookapi.main.dto.user.UserResponseDto;
import com.bookapi.main.dto.user.UserUpdateDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Declares authenticated reader profile endpoints.
 */
@RequestMapping("/api/users")
public interface UserController {

    /**
     * Returns the profile belonging to the authenticated token subject.
     */
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get authenticated user",
            description = "Returns the profile associated with the authenticated JWT."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User profile returned successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 1,
                                      "name": "Peter Jackson",
                                      "email": "peter@example.com",
                                      "role": "MEMBER",
                                      "createdAt": "2026-12-11T20:35:00Z",
                                      "updatedAt": "2026-12-11T20:35:00Z"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid bearer token",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "401 UNAUTHORIZED",
                                      "status": 401,
                                      "detail": "Full authentication is required"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-11T20:35:00Z",
                                      "status": 500,
                                      "error": "Internal Server Error",
                                      "path": "/api/users/me"
                                    }
                                    """)
                    )
            )
    })
    UserResponseDto currentUser(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt
    );

    /**
     * Updates the display name belonging to the authenticated token subject.
     */
    @PatchMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Update authenticated user",
            description = "Updates the display name of the profile associated with the authenticated JWT."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User profile updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserResponseDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 1,
                                      "name": "Peter Jackson",
                                      "email": "peter@example.com",
                                      "role": "MEMBER",
                                      "createdAt": "2026-12-11T20:35:00Z",
                                      "updatedAt": "2026-12-11T20:40:00Z"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Name is blank or exceeds 120 characters",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "Invalid request",
                                      "status": 400,
                                      "detail": "Request validation failed",
                                      "errors": {
                                        "name": "Name is required"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "404", description = "User profile not found")
    })
    UserResponseDto updateCurrentUser(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserUpdateDto request
    );

    /**
     * Changes the password for the authenticated reader after verifying the current password.
     */
    @PatchMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Change authenticated user's password",
            description = "Verifies the current password and stores a BCrypt hash of the new password."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password changed successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Current password is incorrect or password values are invalid",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "400 BAD_REQUEST",
                                      "status": 400,
                                      "detail": "Current password is incorrect"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "404", description = "User profile not found")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "The current password and the replacement password",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = PasswordChangeRequest.class),
                    examples = @ExampleObject(value = """
                            {
                              "currentPassword": "current-password",
                              "newPassword": "new-password"
                            }
                            """)
            )
    )
    void changeCurrentPassword(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PasswordChangeRequest request
    );
}

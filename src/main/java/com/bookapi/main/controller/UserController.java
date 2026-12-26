package com.bookapi.main.controller;

import com.bookapi.main.dto.auth.PasswordChangeRequest;
import com.bookapi.main.dto.user.PublicUserResponseDto;
import com.bookapi.main.dto.user.UserResponseDto;
import com.bookapi.main.dto.user.UserUpdateDto;
import com.bookapi.main.service.AuthService;
import com.bookapi.main.service.FriendshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Provides reader search and authenticated profile management. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final AuthService authService;
    private final FriendshipService friendships;

    @GetMapping
    @Operation(summary = "Find readers by display name")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reader page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid query or pagination")
    })
    public Page<PublicUserResponseDto> searchReaders(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return friendships.searchReaders(userId(jwt), query, page, size);
    }

    @GetMapping("/me")
    @Operation(summary = "Get my profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile returned"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public UserResponseDto currentUser(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return authService.getCurrentUser(userId(jwt));
    }

    @PatchMapping("/me")
    @Operation(summary = "Update my display name")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Invalid display name"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public UserResponseDto updateCurrentUser(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserUpdateDto request
    ) {
        return authService.updateCurrentUser(userId(jwt), request);
    }

    @PatchMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Change my password")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Invalid current or new password"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public void changeCurrentPassword(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PasswordChangeRequest request
    ) {
        authService.changeCurrentPassword(userId(jwt), request);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}

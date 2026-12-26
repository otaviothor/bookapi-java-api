package com.bookapi.main.controller;

import com.bookapi.main.dto.friendship.FriendshipCreateDto;
import com.bookapi.main.dto.friendship.FriendshipResponseDto;
import com.bookapi.main.dto.friendship.FriendResponseDto;
import com.bookapi.main.dto.user.PublicUserResponseDto;
import com.bookapi.main.enums.FriendshipStatus;
import com.bookapi.main.service.FriendshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Provides authenticated friend requests and friend lists. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/me")
@SecurityRequirement(name = "bearerAuth")
public class FriendshipController {

    private final FriendshipService friendships;

    @PostMapping("/friend-requests")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Send a friend request")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Friend request sent"),
            @ApiResponse(responseCode = "400", description = "Cannot send a request to yourself"),
            @ApiResponse(responseCode = "404", description = "Reader not found"),
            @ApiResponse(responseCode = "409", description = "Request or friendship already exists")
    })
    public FriendshipResponseDto request(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody FriendshipCreateDto request
    ) {
        return friendships.request(userId(jwt), request);
    }

    @GetMapping("/friend-requests/incoming")
    @Operation(summary = "List incoming pending friend requests")
    @ApiResponse(responseCode = "200", description = "Pending requests returned")
    public List<FriendshipResponseDto> incoming(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return friendships.incoming(userId(jwt));
    }

    @GetMapping("/friend-requests/outgoing")
    @Operation(summary = "List outgoing pending friend requests")
    @ApiResponse(responseCode = "200", description = "Pending requests returned")
    public List<FriendshipResponseDto> outgoing(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return friendships.outgoing(userId(jwt));
    }

    @PostMapping("/friend-requests/{friendshipId}/accept")
    @Operation(summary = "Accept a friend request")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Friend request accepted"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is no longer pending")
    })
    public FriendshipResponseDto accept(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long friendshipId
    ) {
        return friendships.respond(userId(jwt), friendshipId, FriendshipStatus.ACCEPTED);
    }

    @PostMapping("/friend-requests/{friendshipId}/decline")
    @Operation(summary = "Decline a friend request")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Friend request declined"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is no longer pending")
    })
    public FriendshipResponseDto decline(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long friendshipId
    ) {
        return friendships.respond(userId(jwt), friendshipId, FriendshipStatus.DECLINED);
    }

    @DeleteMapping("/friend-requests/{friendshipId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancel a request or remove a friend")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Request cancelled or friendship removed"),
            @ApiResponse(responseCode = "404", description = "Request or friendship not found")
    })
    public void remove(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long friendshipId
    ) {
        friendships.remove(userId(jwt), friendshipId);
    }

    @GetMapping("/friends")
    @Operation(summary = "List friends")
    @ApiResponse(responseCode = "200", description = "Friends returned")
    public List<FriendResponseDto> friends(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return friendships.friends(userId(jwt));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}

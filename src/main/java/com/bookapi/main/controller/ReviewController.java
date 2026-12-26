package com.bookapi.main.controller;

import com.bookapi.main.dto.review.ReviewRequest;
import com.bookapi.main.dto.review.ReviewResponseDto;
import com.bookapi.main.service.ReviewService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Provides visibility-aware reviews. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class ReviewController {

    private final ReviewService reviews;

    @PostMapping("/users/me/shelf/{entryId}/review")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a review for my shelf entry")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Review created"),
            @ApiResponse(responseCode = "404", description = "Shelf entry not found"),
            @ApiResponse(responseCode = "409", description = "Review already exists")
    })
    public ReviewResponseDto createReview(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long entryId,
            @Valid @RequestBody ReviewRequest request
    ) {
        return reviews.createReview(userId(jwt), entryId, request);
    }

    @PutMapping("/users/me/shelf/{entryId}/review")
    @Operation(summary = "Update my review")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review updated"),
            @ApiResponse(responseCode = "404", description = "Shelf entry or review not found")
    })
    public ReviewResponseDto updateReview(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long entryId,
            @Valid @RequestBody ReviewRequest request
    ) {
        return reviews.updateReview(userId(jwt), entryId, request);
    }

    @GetMapping("/shelf-entries/{entryId}/review")
    @Operation(summary = "Get a visible review")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review returned"),
            @ApiResponse(responseCode = "404", description = "Review or visible shelf entry not found")
    })
    public ReviewResponseDto getReview(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long entryId
    ) {
        return reviews.getReview(userId(jwt), entryId);
    }

    @DeleteMapping("/users/me/shelf/{entryId}/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete my review")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Review deleted"),
            @ApiResponse(responseCode = "404", description = "Shelf entry or review not found")
    })
    public void deleteReview(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long entryId
    ) {
        reviews.deleteReview(userId(jwt), entryId);
    }

    @GetMapping("/users/{userId}/reviews")
    @Operation(summary = "List visible reviews for a reader")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination"),
            @ApiResponse(responseCode = "404", description = "Reader not found")
    })
    public Page<ReviewResponseDto> listReviews(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return reviews.listReviews(userId(jwt), userId, page, size);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}

package com.bookapi.main.service;

import com.bookapi.main.dto.review.ReviewRequest;
import com.bookapi.main.dto.review.ReviewResponseDto;
import com.bookapi.main.entity.Review;
import com.bookapi.main.entity.UserBook;
import com.bookapi.main.mapper.ReviewMapper;
import com.bookapi.main.repository.ReviewRepository;
import com.bookapi.main.repository.UserBookRepository;
import com.bookapi.main.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

/** Manages reviews while enforcing shelf visibility and ownership. */
@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final UserBookRepository shelf;
    private final UserRepository users;
    private final ReviewMapper reviewMapper;

    public ReviewService(
            ReviewRepository reviews,
            UserBookRepository shelf,
            UserRepository users,
            ReviewMapper reviewMapper
    ) {
        this.reviews = reviews;
        this.shelf = shelf;
        this.users = users;
        this.reviewMapper = reviewMapper;
    }

    @Transactional
    public ReviewResponseDto createReview(Long userId, Long entryId, ReviewRequest request) {
        validateReview(request);
        UserBook entry = ownedEntry(userId, entryId);
        if (reviews.findByUserBook_Id(entryId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A review already exists for this shelf entry");
        }
        try {
            return reviewMapper.toResponseDto(reviews.saveAndFlush(Review.create(
                    entry,
                    request.rating(),
                    request.content()
            )));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A review already exists for this shelf entry");
        }
    }

    @Transactional
    public ReviewResponseDto updateReview(Long userId, Long entryId, ReviewRequest request) {
        validateReview(request);
        ownedEntry(userId, entryId);
        Review review = reviews.findByUserBook_Id(entryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
        review.update(request.rating(), request.content());
        return reviewMapper.toResponseDto(reviews.saveAndFlush(review));
    }

    @Transactional(readOnly = true)
    public ReviewResponseDto getReview(Long readerId, Long entryId) {
        visibleEntry(readerId, entryId);
        return reviews.findByUserBook_Id(entryId)
                .map(reviewMapper::toResponseDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponseDto> listReviews(Long readerId, Long ownerId, int page, int size) {
        if (!users.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reader not found");
        }
        Pageable pageable = PageRequests.create(page, size, "createdAt", "desc", Set.of("createdAt"));
        return reviews.findVisibleReviews(readerId, ownerId, pageable).map(reviewMapper::toResponseDto);
    }

    @Transactional
    public void deleteReview(Long userId, Long entryId) {
        ownedEntry(userId, entryId);
        Review review = reviews.findByUserBook_Id(entryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
        reviews.delete(review);
    }

    private UserBook ownedEntry(Long userId, Long entryId) {
        return shelf.findById(entryId)
                .filter(entry -> entry.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shelf entry not found"));
    }

    private UserBook visibleEntry(Long readerId, Long entryId) {
        return shelf.findVisibleEntry(readerId, entryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shelf entry not found"));
    }

    private void validateReview(ReviewRequest request) {
        if (request.rating() == null && (request.content() == null || request.content().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A review needs a rating or written content");
        }
    }
}

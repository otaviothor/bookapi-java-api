package com.bookapi.main.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

/** Persistence model for an optional rating and written review of a shelf book. */
@Entity
@Table(
        name = "reviews",
        uniqueConstraints = @UniqueConstraint(name = "uq_reviews_user_book", columnNames = "user_book_id")
)
@Getter
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_book_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserBook userBook;

    @Column
    private Short rating;

    @Column(columnDefinition = "TEXT")
    private String content;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Creates a review for a reader-owned shelf entry. */
    public static Review create(UserBook userBook, Short rating, String content) {
        Review review = new Review();
        review.userBook = userBook;
        review.update(rating, content);
        return review;
    }

    /** Replaces the optional rating and review text. */
    public void update(Short rating, String content) {
        this.rating = rating;
        this.content = content == null || content.isBlank() ? null : content.trim();
    }

    /** Required by JPA when loading a review from the database. */
    protected Review() {}
}

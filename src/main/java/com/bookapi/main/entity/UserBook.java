package com.bookapi.main.entity;

import com.bookapi.main.enums.ReadingStatus;
import com.bookapi.main.enums.ShelfVisibility;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Getter;

import java.time.Instant;

/** Persistence model connecting a reader's shelf entry to a catalog book. */
@Entity
@Table(
        name = "user_books",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_user_books_user_book",
                columnNames = {"user_id", "book_id"}
        )
)
@Getter
public class UserBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReadingStatus status = ReadingStatus.WANT_TO_READ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShelfVisibility visibility = ShelfVisibility.PRIVATE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Creates a shelf entry with the selected reading status and visibility. */
    public static UserBook create(User user, Book book, ReadingStatus status, ShelfVisibility visibility) {
        UserBook entry = new UserBook();
        entry.user = user;
        entry.book = book;
        entry.status = status == null ? ReadingStatus.WANT_TO_READ : status;
        entry.visibility = visibility == null ? ShelfVisibility.PRIVATE : visibility;
        return entry;
    }

    /** Updates reading status and audience for this shelf entry. */
    public void update(ReadingStatus status, ShelfVisibility visibility) {
        if (status != null) {
            this.status = status;
        }
        if (visibility != null) {
            this.visibility = visibility;
        }
    }

    /** Required by JPA when loading a shelf entry from the database. */
    protected UserBook() {}
}

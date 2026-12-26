ALTER TABLE books
    ADD COLUMN isbn VARCHAR(20),
    ADD COLUMN publication_year INTEGER;

CREATE UNIQUE INDEX uq_books_isbn
    ON books (isbn)
    WHERE isbn IS NOT NULL;

ALTER TABLE user_books
    ADD COLUMN visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    ADD CONSTRAINT chk_user_books_visibility
        CHECK (visibility IN ('PRIVATE', 'FRIENDS', 'PUBLIC'));

ALTER TABLE comments
    ADD COLUMN review_id BIGINT REFERENCES reviews(id) ON DELETE CASCADE;

CREATE INDEX idx_comments_review_created ON comments(review_id, created_at);

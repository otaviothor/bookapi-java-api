CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    user_book_id BIGINT NOT NULL,
    rating SMALLINT,
    content TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_reviews_user_book UNIQUE (user_book_id),
    CONSTRAINT fk_reviews_user_book FOREIGN KEY (user_book_id)
        REFERENCES user_books(id) ON DELETE CASCADE,
    CONSTRAINT chk_reviews_rating CHECK (rating IS NULL OR rating BETWEEN 1 AND 5),
    CONSTRAINT chk_reviews_content_not_blank CHECK (content IS NULL OR BTRIM(content) <> '')
);

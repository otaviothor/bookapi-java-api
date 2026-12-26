DROP INDEX IF EXISTS uq_books_isbn;

ALTER TABLE books
    DROP COLUMN isbn,
    DROP COLUMN publication_year;

INSERT INTO books (title, author)
SELECT seed.title, seed.author
FROM (
    VALUES
        ('The Hobbit', 'J.R.R. Tolkien'),
        ('The Fellowship of the Ring', 'J.R.R. Tolkien'),
        ('The Two Towers', 'J.R.R. Tolkien'),
        ('The Return of the King', 'J.R.R. Tolkien'),
        ('The Silmarillion', 'J.R.R. Tolkien'),
        ('The Lion, the Witch and the Wardrobe', 'C.S. Lewis'),
        ('Prince Caspian', 'C.S. Lewis'),
        ('The Voyage of the Dawn Treader', 'C.S. Lewis'),
        ('The Silver Chair', 'C.S. Lewis'),
        ('The Magician''s Nephew', 'C.S. Lewis'),
        ('The Horse and His Boy', 'C.S. Lewis'),
        ('The Last Battle', 'C.S. Lewis'),
        ('Harry Potter and the Philosopher''s Stone', 'J.K. Rowling'),
        ('Harry Potter and the Chamber of Secrets', 'J.K. Rowling'),
        ('Harry Potter and the Prisoner of Azkaban', 'J.K. Rowling'),
        ('Harry Potter and the Goblet of Fire', 'J.K. Rowling'),
        ('Harry Potter and the Order of the Phoenix', 'J.K. Rowling'),
        ('Harry Potter and the Half-Blood Prince', 'J.K. Rowling'),
        ('Harry Potter and the Deathly Hallows', 'J.K. Rowling'),
        ('A Game of Thrones', 'George R.R. Martin'),
        ('A Clash of Kings', 'George R.R. Martin'),
        ('Mistborn: The Final Empire', 'Brandon Sanderson'),
        ('The Name of the Wind', 'Patrick Rothfuss'),
        ('The Way of Kings', 'Brandon Sanderson'),
        ('The Eye of the World', 'Robert Jordan'),
        ('Killing Floor', 'Lee Child'),
        ('Die Trying', 'Lee Child'),
        ('Tripwire', 'Lee Child'),
        ('One Shot', 'Lee Child'),
        ('The Hard Way', 'Lee Child'),
        ('The Bourne Identity', 'Robert Ludlum'),
        ('The Bourne Supremacy', 'Robert Ludlum'),
        ('The Hunt for Red October', 'Tom Clancy'),
        ('Jurassic Park', 'Michael Crichton'),
        ('The Da Vinci Code', 'Dan Brown'),
        ('Angels & Demons', 'Dan Brown'),
        ('The Silence of the Lambs', 'Thomas Harris'),
        ('Red Dragon', 'Thomas Harris'),
        ('Gone Girl', 'Gillian Flynn'),
        ('The Girl with the Dragon Tattoo', 'Stieg Larsson'),
        ('The Girl on the Train', 'Paula Hawkins'),
        ('Shutter Island', 'Dennis Lehane'),
        ('The Firm', 'John Grisham'),
        ('The Day of the Jackal', 'Frederick Forsyth'),
        ('The Andromeda Strain', 'Michael Crichton'),
        ('The Hound of the Baskervilles', 'Arthur Conan Doyle'),
        ('A Study in Scarlet', 'Arthur Conan Doyle'),
        ('The Adventures of Sherlock Holmes', 'Arthur Conan Doyle'),
        ('The Memoirs of Sherlock Holmes', 'Arthur Conan Doyle'),
        ('The Sign of the Four', 'Arthur Conan Doyle')
) AS seed(title, author)
WHERE NOT EXISTS (
    SELECT 1
    FROM books existing
    WHERE lower(btrim(existing.title)) = lower(seed.title)
      AND lower(btrim(existing.author)) = lower(seed.author)
);

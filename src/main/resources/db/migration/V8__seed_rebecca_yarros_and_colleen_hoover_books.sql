INSERT INTO books (title, author, description, cover_image_url)
SELECT seed.title, seed.author, seed.description, seed.cover_image_url
FROM (
    VALUES
        ('Fourth Wing', 'Rebecca Yarros', 'Violet Sorrengail is forced into the deadly world of dragon riders, where survival depends on courage, alliances, and a bond with a dragon.', 'https://covers.openlibrary.org/b/isbn/9781649374042-L.jpg?default=false'),
        ('Iron Flame', 'Rebecca Yarros', 'Violet returns to Basgiath War College as new threats, political secrets, and the demands of dragon-rider training intensify.', 'https://covers.openlibrary.org/b/isbn/9781649374172-L.jpg?default=false'),
        ('Onyx Storm', 'Rebecca Yarros', 'Violet ventures beyond the wards in search of allies and answers as danger closes in on Navarre.', 'https://covers.openlibrary.org/b/isbn/9781649374189-L.jpg?default=false'),
        ('The Last Letter', 'Rebecca Yarros', 'After a soldier dies overseas, his closest friend travels to Colorado to deliver a final letter and finds a family in need of help.', 'https://covers.openlibrary.org/b/isbn/9781538728628-L.jpg?default=false'),
        ('The Things We Leave Unfinished', 'Rebecca Yarros', 'A woman helping finish her great-grandmother’s unfinished novel clashes with its new co-author and uncovers a love story from the past.', 'https://covers.openlibrary.org/b/isbn/9781538736890-L.jpg?default=false'),
        ('It Ends with Us', 'Colleen Hoover', 'Lily builds a new life in Boston, but a relationship with a neurosurgeon forces her to confront painful patterns from her past.', 'https://covers.openlibrary.org/b/isbn/9781501110368-L.jpg?default=false'),
        ('It Starts with Us', 'Colleen Hoover', 'Lily and Atlas reconnect and consider a future together while navigating the challenges of co-parenting and starting over.', 'https://covers.openlibrary.org/b/isbn/9781501162700-L.jpg?default=false'),
        ('Verity', 'Colleen Hoover', 'A struggling writer accepts a job completing a bestselling author’s series and discovers a disturbing manuscript in the author’s home.', 'https://covers.openlibrary.org/b/isbn/9781538724736-L.jpg?default=false'),
        ('Ugly Love', 'Colleen Hoover', 'Two people agree to keep their relationship casual, but the rules they set become harder to follow as their feelings deepen.', 'https://covers.openlibrary.org/b/isbn/9781476753188-L.jpg?default=false'),
        ('Reminders of Him', 'Colleen Hoover', 'After prison, Kenna returns to the town where she lost everything and tries to rebuild a relationship with the daughter she has never met.', 'https://covers.openlibrary.org/b/isbn/9781542025607-L.jpg?default=false')
) AS seed(title, author, description, cover_image_url)
WHERE NOT EXISTS (
    SELECT 1
    FROM books existing
    WHERE lower(btrim(existing.title)) = lower(seed.title)
      AND lower(btrim(existing.author)) = lower(seed.author)
);

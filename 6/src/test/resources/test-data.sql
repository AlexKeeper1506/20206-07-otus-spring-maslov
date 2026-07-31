-- Insert authors (idempotent)
MERGE INTO authors (id, first_name, last_name) KEY(id) VALUES
    (1, 'Joshua', 'Bloch'),
    (2, 'Robert', 'Martin'),
    (3, 'Martin', 'Fowler'),
    (4, 'Erich', 'Gamma'),
    (5, 'Brian', 'Goetz'),
    (6, 'Kent', 'Beck'),
    (7, 'Andrew', 'Hunt'),
    (8, 'David', 'Thomas');

-- Insert genres (idempotent)
MERGE INTO genres (id, name) KEY(id) VALUES
    (1, 'Programming'),
    (2, 'Software Design'),
    (3, 'Java'),
    (4, 'Computer Science'),
    (5, 'Agile'),
    (6, 'Software Craftsmanship'),
    (7, 'Object-Oriented Design'),
    (8, 'Enterprise Architecture');

-- Insert books (idempotent)
MERGE INTO books (id, title, isbn, publication_year) KEY(id) VALUES
    (1, 'Effective Java', '978-0134685991', 2018),
    (2, 'Clean Code', '978-0132350884', 2008),
    (3, 'Design Patterns', '978-0201633610', 1994),
    (4, 'Java Concurrency in Practice', '978-0321349606', 2006),
    (5, 'Refactoring', '978-0134757599', 2018),
    (6, 'The Pragmatic Programmer', '978-0135957059', 2019),
    (7, 'Test Driven Development', '978-0321146533', 2002),
    (8, 'Patterns of Enterprise Application Architecture', '978-0321127426', 2002);

-- Insert book-author relationships (idempotent)
MERGE INTO book_authors (book_id, author_id) KEY(book_id, author_id) VALUES
    (1, 1), (2, 2), (3, 4), (3, 6), (4, 5),
    (5, 6), (5, 3), (6, 7), (6, 8), (7, 6), (8, 3);

-- Insert book-genre relationships (idempotent)
MERGE INTO book_genres (book_id, genre_id) KEY(book_id, genre_id) VALUES
    (1, 1), (1, 3), (2, 1), (2, 2), (2, 6),
    (3, 2), (3, 4), (3, 7), (4, 1), (4, 3),
    (5, 1), (5, 2), (5, 6), (6, 1), (6, 2),
    (6, 6), (7, 1), (7, 5), (8, 2), (8, 8);

-- Reset sequences for auto-increment columns
ALTER TABLE authors ALTER COLUMN id RESTART WITH 100;
ALTER TABLE genres ALTER COLUMN id RESTART WITH 100;
ALTER TABLE books ALTER COLUMN id RESTART WITH 100;
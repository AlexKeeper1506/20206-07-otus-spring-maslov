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
    (1, 1),  -- Effective Java - Joshua Bloch
    (2, 2),  -- Clean Code - Robert Martin
    (3, 4),  -- Design Patterns - Erich Gamma
    (3, 6),  -- Design Patterns - Kent Beck
    (4, 5),  -- Java Concurrency in Practice - Brian Goetz
    (5, 6),  -- Refactoring - Kent Beck
    (5, 3),  -- Refactoring - Martin Fowler
    (6, 7),  -- The Pragmatic Programmer - Andrew Hunt
    (6, 8),  -- The Pragmatic Programmer - David Thomas
    (7, 6),  -- Test Driven Development - Kent Beck
    (8, 3);  -- Patterns of Enterprise Application Architecture - Martin Fowler

-- Insert book-genre relationships (idempotent)
MERGE INTO book_genres (book_id, genre_id) KEY(book_id, genre_id) VALUES
    (1, 1),  -- Effective Java - Programming
    (1, 3),  -- Effective Java - Java
    (2, 1),  -- Clean Code - Programming
    (2, 2),  -- Clean Code - Software Design
    (2, 6),  -- Clean Code - Software Craftsmanship
    (3, 2),  -- Design Patterns - Software Design
    (3, 4),  -- Design Patterns - Computer Science
    (3, 7),  -- Design Patterns - Object-Oriented Design
    (4, 1),  -- Java Concurrency in Practice - Programming
    (4, 3),  -- Java Concurrency in Practice - Java
    (5, 1),  -- Refactoring - Programming
    (5, 2),  -- Refactoring - Software Design
    (5, 6),  -- Refactoring - Software Craftsmanship
    (6, 1),  -- The Pragmatic Programmer - Programming
    (6, 2),  -- The Pragmatic Programmer - Software Design
    (6, 6),  -- The Pragmatic Programmer - Software Craftsmanship
    (7, 1),  -- Test Driven Development - Programming
    (7, 5),  -- Test Driven Development - Agile
    (8, 2),  -- Patterns of Enterprise Application Architecture - Software Design
    (8, 8);  -- Patterns of Enterprise Application Architecture - Enterprise Architecture

-- Reset sequences to continue after the highest existing ID
ALTER TABLE authors ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM authors);
ALTER TABLE genres ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM genres);
ALTER TABLE books ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM books);
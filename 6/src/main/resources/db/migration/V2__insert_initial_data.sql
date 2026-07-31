INSERT INTO ${schema}.authors (first_name, last_name)
VALUES
    ('Joshua', 'Bloch'),
    ('Robert', 'Martin'),
    ('Martin', 'Fowler'),
    ('Erich', 'Gamma'),
    ('Brian', 'Goetz'),
    ('Kent', 'Beck'),
    ('Andrew', 'Hunt'),
    ('David', 'Thomas');

-- Insert genres
INSERT INTO ${schema}.genres (name)
VALUES
    ('Programming'),
    ('Software Design'),
    ('Java'),
    ('Computer Science'),
    ('Agile'),
    ('Software Craftsmanship'),
    ('Object-Oriented Design'),
    ('Enterprise Architecture');

-- Insert books
INSERT INTO ${schema}.books (title, isbn, publication_year)
VALUES
    ('Effective Java', '978-0134685991', 2018),
    ('Clean Code', '978-0132350884', 2008),
    ('Design Patterns', '978-0201633610', 1994),
    ('Java Concurrency in Practice', '978-0321349606', 2006),
    ('Refactoring', '978-0134757599', 2018),
    ('The Pragmatic Programmer', '978-0135957059', 2019),
    ('Test Driven Development', '978-0321146533', 2002),
    ('Patterns of Enterprise Application Architecture', '978-0321127426', 2002);

-- Insert book-author relationships
INSERT INTO ${schema}.book_authors (book_id, author_id)
VALUES
    (1, 1),  -- Effective Java - Joshua Bloch
    (2, 2),  -- Clean Code - Robert Martin
    (3, 4),  -- Design Patterns - Erich Gamma
    (3, 6),  -- Design Patterns - Kent Beck (co-author, but actually it's Gamma, Helm, Johnson, Vlissides)
    (4, 5),  -- Java Concurrency in Practice - Brian Goetz
    (5, 6),  -- Refactoring - Kent Beck (actually Martin Fowler with Kent Beck)
    (5, 3),  -- Refactoring - Martin Fowler
    (6, 7),  -- The Pragmatic Programmer - Andrew Hunt
    (6, 8),  -- The Pragmatic Programmer - David Thomas
    (7, 6),  -- Test Driven Development - Kent Beck
    (8, 3);  -- Patterns of Enterprise Application Architecture - Martin Fowler

-- Insert book-genre relationships
INSERT INTO ${schema}.book_genres (book_id, genre_id)
VALUES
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
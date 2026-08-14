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

-- Insert comments
MERGE INTO comments (id, text, book_id, created_at) KEY(id) VALUES
    (1, 'A must-read for every Java developer. The updated edition covers modern Java features.', 1, '2024-01-15 10:00:00'),
    (2, 'Changed my perspective on writing clean, maintainable code.', 2, '2024-02-20 14:30:00'),
    (3, 'Every developer should read this book at least once in their career.', 2, '2024-03-05 09:00:00'),
    (4, 'The classic book on design patterns, still relevant today.', 3, '2024-03-10 09:15:00'),
    (5, 'Essential reading for understanding software architecture patterns.', 3, '2024-04-15 11:30:00'),
    (6, 'The Gang of Four created a timeless masterpiece.', 3, '2024-05-20 16:45:00'),
    (7, 'Excellent coverage of concurrency concepts in Java.', 4, '2024-04-05 16:45:00'),
    (8, 'The best resource for understanding Java concurrency and multithreading.', 4, '2024-05-10 10:00:00'),
    (9, 'Practical examples make complex concepts easy to understand.', 4, '2024-06-15 13:20:00'),
    (10, 'A must-have for any serious Java developer working with threads.', 4, '2024-07-01 09:30:00'),
    (11, 'Great practical advice on improving existing code.', 5, '2024-05-12 11:20:00'),
    (12, 'Refactoring techniques that every developer should know.', 5, '2024-06-01 14:00:00'),
    (13, 'The step-by-step approach makes refactoring less intimidating.', 5, '2024-06-20 10:45:00'),
    (14, 'Transformed how I approach code maintenance and improvement.', 5, '2024-07-10 15:30:00'),
    (15, 'Martin Fowler explains complex refactoring patterns with clarity.', 5, '2024-08-01 08:15:00');

-- Insert users with different roles (passwords are BCrypt encoded)
-- Default passwords: admin123, librarian123, editor123, viewer123
MERGE INTO users (id, username, password, role, enabled) KEY(id) VALUES
    (1, 'admin', '$2a$10$MRVlV3S2oVTrOMLSlYuCPuFlUa608qA9.G/4dL7dAKAF12OyeFw5W', 'ADMIN', TRUE),
    (2, 'librarian', '$2a$10$08OY6EN7KpYCQKzjuTQCX.6bqWJNpj3UM3ndBUYpIV26VSzl0Sd8C', 'LIBRARIAN', TRUE),
    (3, 'editor', '$2a$10$D9dYpiOAfGFtAYkB9T7ajehjHUzHEUOpf1Dc5/cPWNVhEbB7mhpfC', 'EDITOR', TRUE),
    (4, 'viewer', '$2a$10$wmgzP/wG.A2L4TYhEfZkWusraZAPlAFStDcmrSIMgXdDq7oN8PQsu', 'VIEWER', TRUE);

-- Reset sequences to continue after the highest existing ID
ALTER TABLE authors ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM authors);
ALTER TABLE genres ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM genres);
ALTER TABLE books ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM books);
ALTER TABLE comments ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM comments);
ALTER TABLE users ALTER COLUMN id RESTART WITH (SELECT MAX(id) + 1 FROM users);
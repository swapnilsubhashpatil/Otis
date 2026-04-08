INSERT INTO books (isbn, title, author, publisher, category, total_copies, available_copies)
VALUES
('9780134685991', 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', 'Programming', 5, 5),
('9781491950357', 'Designing Data-Intensive Applications', 'Martin Kleppmann', 'O''Reilly', 'Data', 3, 3),
('9780132350884', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 'Programming', 4, 4)
ON CONFLICT (isbn) DO NOTHING;

INSERT INTO digital_resources (title, resource_type, category, url_or_path, is_premium)
VALUES
('Intro to Cloud Computing', 'VIDEO', 'Cloud', 'https://example.com/resources/cloud-intro', false),
('Modern React Handbook', 'EBOOK', 'Programming', 'https://example.com/resources/react-handbook', true),
('Journal of Applied AI - Vol 1', 'JOURNAL', 'AI', 'https://example.com/resources/applied-ai-vol1', true)
ON CONFLICT DO NOTHING;

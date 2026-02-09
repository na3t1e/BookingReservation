-- Вставка тестовых данных в таблицу reader
insert into reader (id, username, password, role, full_name) values
(1, 'admin', '$2a$10$XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX', 'ADMIN', 'System Administrator');

-- Вставка тестовых данных в таблицу book
insert into book (title, author, isbn, available_copies) values
('Clean Code', 'Robert C. Martin', '9780132350884', 3),
('Effective Java', 'Joshua Bloch', '9780134685991', 2);
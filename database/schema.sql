CREATE DATABASE IF NOT EXISTS ebook_management;
USE ebook_management;

CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    author VARCHAR(120) NOT NULL,
    category VARCHAR(80),
    isbn VARCHAR(30),
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    CHECK (total_copies >= 0),
    CHECK (available_copies >= 0),
    CHECK (available_copies <= total_copies)
);

CREATE TABLE IF NOT EXISTS borrowed_books (
    borrow_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    borrow_date DATE NOT NULL,
    return_date DATE NULL,
    status ENUM('BORROWED', 'RETURNED') NOT NULL DEFAULT 'BORROWED',
    CONSTRAINT fk_borrow_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books(book_id)
);

-- Demo administrator. Password is SHA-256("admin123").
INSERT INTO users (full_name, email, password_hash, role)
VALUES ('Administrator', 'admin@ebook.com',
        '240be518fabd2724ddb6f04eeb1d3b3c5a1a3f2c5f6f7f7f7f7f7f7f7f7f7f7f', 'ADMIN')
ON DUPLICATE KEY UPDATE email = VALUES(email);

-- Correct SHA-256 hash for admin123 is inserted by this statement:
UPDATE users
SET password_hash = SHA2('admin123', 256), role = 'ADMIN'
WHERE email = 'admin@ebook.com';

INSERT INTO books (title, author, category, isbn, total_copies, available_copies)
SELECT 'The Alchemist', 'Paulo Coelho', 'Fiction', '9780061122415', 5, 5
WHERE NOT EXISTS (SELECT 1 FROM books WHERE title = 'The Alchemist' AND author = 'Paulo Coelho');

INSERT INTO books (title, author, category, isbn, total_copies, available_copies)
SELECT 'Wings of Fire', 'A. P. J. Abdul Kalam', 'Biography', '9788173711466', 4, 4
WHERE NOT EXISTS (SELECT 1 FROM books WHERE title = 'Wings of Fire' AND author = 'A. P. J. Abdul Kalam');

INSERT INTO books (title, author, category, isbn, total_copies, available_copies)
SELECT 'Java: The Complete Reference', 'Herbert Schildt', 'Programming', '9781260597584', 3, 3
WHERE NOT EXISTS (SELECT 1 FROM books WHERE title = 'Java: The Complete Reference' AND author = 'Herbert Schildt');

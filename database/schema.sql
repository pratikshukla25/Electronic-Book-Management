CREATE DATABASE ebook_management;
USE ebook_management;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(50),
    role VARCHAR(10)
);       

CREATE TABLE books (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100),
    author VARCHAR(100),
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE borrowed_books (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    book_id INT,
    borrow_date DATE,
    return_date DATE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);

INSERT INTO users(name, email, password, role)
VALUES ('Admin', 'admin@ebook.com', 'admin123', 'ADMIN');

INSERT INTO books(title, author, available)
VALUES ('Wings of Fire', 'A. P. J. Abdul Kalam', TRUE);

INSERT INTO books(title, author, available)
VALUES ('The Alchemist', 'Paulo Coelho', TRUE);

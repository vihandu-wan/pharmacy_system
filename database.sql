DROP DATABASE IF EXISTS book_rental_db;
CREATE DATABASE book_rental_db;
USE book_rental_db;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    author VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    quantity INT NOT NULL DEFAULT 0
);

CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(120)
);

CREATE TABLE rentals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    customer_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE NULL,
    fine DECIMAL(10,2) DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'RENTED',
    CONSTRAINT fk_rental_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_rental_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

INSERT INTO users(username, password, role) VALUES
('admin', 'admin123', 'ADMIN'),
('staff', 'staff123', 'STAFF');

INSERT INTO books(title, author, category, quantity) VALUES
('Clean Code', 'Robert C. Martin', 'Programming', 5),
('Atomic Habits', 'James Clear', 'Self Development', 4),
('The Alchemist', 'Paulo Coelho', 'Novel', 6),
('Java: The Complete Reference', 'Herbert Schildt', 'Programming', 3);

INSERT INTO customers(name, phone, email) VALUES
('Kamal Perera', '0771234567', 'kamal@example.com'),
('Nimal Silva', '0719876543', 'nimal@example.com');

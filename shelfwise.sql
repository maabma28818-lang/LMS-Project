-- shelfwise.sql
CREATE DATABASE IF NOT EXISTS shelfwise_db;
USE shelfwise_db;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(64) NOT NULL,
  role ENUM('admin','user') NOT NULL
);

CREATE TABLE IF NOT EXISTS books (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(150),
  genre VARCHAR(100),
  publication_year INT,
  quantity INT DEFAULT 1,
  available INT DEFAULT 1
);

CREATE TABLE IF NOT EXISTS book_requests (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  book_id INT NOT NULL,
  request_date DATETIME DEFAULT CURRENT_TIMESTAMP,
  status ENUM('pending','approved','rejected') DEFAULT 'pending',
  FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- sample accounts (hashed with sha256):
-- admin/admin123  => 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- user/user123    => e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446

INSERT IGNORE INTO users (username, password_hash, role) VALUES
('admin','240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9','admin'),
('user','e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446','user');

INSERT INTO books (title, author, genre, publication_year, quantity, available) VALUES
('Introduction to Java', 'James Gosling', 'Programming', 2015, 3, 3);

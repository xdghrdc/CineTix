CREATE DATABASE IF NOT EXISTS cinetix_db;
USE cinetix_db;

-- 1. Tabel Users (Customer & Admin dalam satu tabel - Single Table Inheritance)
CREATE TABLE users (
    id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    wallet_balance DOUBLE DEFAULT 0.0
);

-- 2. Tabel Films
CREATE TABLE films (
    id VARCHAR(20) PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    duration_minutes INT NOT NULL,
    age_rating ENUM('SU', 'R13', 'D17', 'D21') NOT NULL,
    status ENUM('NOW_PLAYING', 'COMING_SOON') NOT NULL,
    poster_url VARCHAR(255),
    synopsis TEXT
);

-- 3. Tabel Cinemas
CREATE TABLE cinemas (
    id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    address VARCHAR(255)
);

-- 4. Tabel Studios
CREATE TABLE studios (
    id VARCHAR(20) PRIMARY KEY,
    cinema_id VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    studio_type ENUM('REGULAR', 'PREMIUM') NOT NULL,
    capacity INT NOT NULL,
    FOREIGN KEY (cinema_id) REFERENCES cinemas(id) ON DELETE CASCADE
);

-- 5. Tabel Schedules
CREATE TABLE schedules (
    id VARCHAR(20) PRIMARY KEY,
    film_id VARCHAR(20) NOT NULL,
    studio_id VARCHAR(20) NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    base_price DOUBLE NOT NULL,
    FOREIGN KEY (film_id) REFERENCES films(id) ON DELETE CASCADE,
    FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE
);

-- 6. Tabel Seats
CREATE TABLE seats (
    id VARCHAR(20) PRIMARY KEY,
    studio_id VARCHAR(20) NOT NULL,
    seat_code VARCHAR(10) NOT NULL,
    seat_type ENUM('REGULAR', 'SWEETBOX') NOT NULL,
    FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE
);

-- 7. Tabel Vouchers
CREATE TABLE vouchers (
    code VARCHAR(30) PRIMARY KEY,
    voucher_type ENUM('PERCENTAGE', 'FIXED') NOT NULL,
    discount_value DOUBLE NOT NULL,
    max_discount DOUBLE DEFAULT NULL,
    min_purchase DOUBLE DEFAULT 0.0,
    is_active BOOLEAN DEFAULT TRUE
);

-- 8. Tabel Bookings
CREATE TABLE bookings (
    id VARCHAR(20) PRIMARY KEY,
    user_id VARCHAR(20) NOT NULL,
    schedule_id VARCHAR(20) NOT NULL,
    seat_id VARCHAR(20) NOT NULL,
    voucher_code VARCHAR(30) DEFAULT NULL,
    total_price DOUBLE NOT NULL,
    status ENUM('PENDING', 'PAID', 'CANCELLED') DEFAULT 'PENDING',
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (schedule_id) REFERENCES schedules(id),
    FOREIGN KEY (seat_id) REFERENCES seats(id),
    FOREIGN KEY (voucher_code) REFERENCES vouchers(code)
);

-- 9. Tabel Payments
CREATE TABLE payments (
    id VARCHAR(20) PRIMARY KEY,
    booking_id VARCHAR(20) NOT NULL UNIQUE,
    method ENUM('EWALLET', 'QRIS') NOT NULL,
    amount DOUBLE NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('SUCCESS', 'FAILED') NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

-- Dummy Data Insertion

-- Users (1 Admin, 1 Customer)
INSERT INTO users (id, name, email, password, role, wallet_balance) VALUES
('USR-001', 'Admin CineTix', 'admin@cinetix.com', 'admin123', 'ADMIN', 0),
('USR-002', 'Rafi Akmal', 'rafi@cinetix.com', 'rafi123', 'CUSTOMER', 250000);

-- Films (3 Film)
INSERT INTO films (id, title, genre, duration_minutes, age_rating, status, poster_url, synopsis) VALUES
('FLM-001', 'Interstellar', 'Sci-Fi', 169, 'R13', 'NOW_PLAYING', 'https://via.placeholder.com/300x450?text=Interstellar', 'Perjalanan penjelajah ruang angkasa mencari planet baru bagi umat manusia.'),
('FLM-002', 'Spider-Man: Across the Spider-Verse', 'Animation', 140, 'SU', 'NOW_PLAYING', 'https://via.placeholder.com/300x450?text=Spider-Verse', 'Miles Morales melintasi multiverse dan bertemu tim Spider-Society.'),
('FLM-003', 'Dune: Part Two', 'Action', 166, 'R13', 'COMING_SOON', 'https://via.placeholder.com/300x450?text=Dune+Part+Two', 'Paul Atreides bersatu dengan suku Fremen dalam misi balas dendam.');

-- Cinema (1 Bioskop)
INSERT INTO cinemas (id, name, city, address) VALUES
('CIN-001', 'CineTix Trans Studio Mall', 'Bandung', 'Jl. Gatot Subroto No.289');

-- Studios (2 Studio: 1 Regular, 1 Premium)
INSERT INTO studios (id, cinema_id, name, studio_type, capacity) VALUES
('STD-001', 'CIN-001', 'Studio 1', 'REGULAR', 6),
('STD-002', 'CIN-001', 'Studio Premiere', 'PREMIUM', 4);

-- Seats (Kursi untuk Studio 1 dan Studio Premiere)
INSERT INTO seats (id, studio_id, seat_code, seat_type) VALUES
('SEAT-101', 'STD-001', 'A1', 'REGULAR'),
('SEAT-102', 'STD-001', 'A2', 'REGULAR'),
('SEAT-103', 'STD-001', 'A3', 'REGULAR'),
('SEAT-104', 'STD-001', 'B1', 'SWEETBOX'),
('SEAT-105', 'STD-001', 'B2', 'SWEETBOX'),
('SEAT-106', 'STD-001', 'B3', 'REGULAR'),
('SEAT-201', 'STD-002', 'V1', 'SWEETBOX'),
('SEAT-202', 'STD-002', 'V2', 'SWEETBOX'),
('SEAT-203', 'STD-002', 'V3', 'REGULAR'),
('SEAT-204', 'STD-002', 'V4', 'REGULAR');

-- Schedules (3 Jadwal Tayang)
INSERT INTO schedules (id, film_id, studio_id, show_date, show_time, base_price) VALUES
('SCH-001', 'FLM-001', 'STD-001', '2026-12-23', '14:00:00', 45000),
('SCH-002', 'FLM-001', 'STD-002', '2026-12-23', '19:00:00', 45000),
('SCH-003', 'FLM-002', 'STD-001', '2026-12-23', '16:30:00', 40000);

-- Vouchers (2 Kode Promo)
INSERT INTO vouchers (code, voucher_type, discount_value, max_discount, min_purchase, is_active) VALUES
('HEMAT10', 'PERCENTAGE', 10, 15000, 40000, TRUE),
('POTONG15K', 'FIXED', 15000, NULL, 50000, TRUE);
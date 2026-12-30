CREATE DATABASE IF NOT EXISTS cinetixSE cinetix;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS booking_seats;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS vouchers;
DROP TABLE IF EXISTS schedules;
DROP TABLE IF EXISTS seats;
DROP TABLE IF EXISTS studios;
DROP TABLE IF EXISTS cinemas;
DROP TABLE IF EXISTS films;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id              VARCHAR(50)    NOT NULL,
    name            VARCHAR(100)   NOT NULL,
    email           VARCHAR(120)   NOT NULL,
    password        VARCHAR(255)   NOT NULL,
    role            ENUM('CUSTOMER', 'ADMIN') NOT NULL,
    wallet_balance  DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_wallet_non_negative CHECK (wallet_balance >= 0)
);
CREATE TABLE films (
    id                VARCHAR(50)  NOT NULL,
    title             VARCHAR(150) NOT NULL,
    genre             VARCHAR(80)  NOT NULL,
    duration_minutes  INT          NOT NULL,
    synopsis          TEXT         NOT NULL,
    age_rating        ENUM('SU', 'R13', 'D17', 'D21') NOT NULL,
    status            ENUM('NOW_SHOWING', 'COMING_SOON') NOT NULL,
    CONSTRAINT pk_films PRIMARY KEY (id),
    CONSTRAINT chk_films_duration_positive CHECK (duration_minutes > 0)
) ENGINE=InnoDB;

CREATE TABLE cinemas (
    id           VARCHAR(50)  NOT NULL,
    chain_name   VARCHAR(80)  NOT NULL,
    branch_name  VARCHAR(120) NOT NULL,
    city         VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_cinemas PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE studios (
    id                VARCHAR(50)   NOT NULL,
    cinema_id         VARCHAR(50)   NOT NULL,
    name              VARCHAR(80)   NOT NULL,
    type              ENUM('REGULAR', 'PREMIUM') NOT NULL,
    `rows`            INT           NOT NULL,
    seats_per_row     INT           NOT NULL,
    price_multiplier  DECIMAL(4, 2) NOT NULL DEFAULT 1.00,
    screen_type       VARCHAR(60)   NULL,
    sweetbox_rows     INT           NULL,
    CONSTRAINT pk_studios PRIMARY KEY (id),
    CONSTRAINT fk_studios_cinema
        FOREIGN KEY (cinema_id) REFERENCES cinemas (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_studios_grid_positive CHECK (`rows` > 0 AND seats_per_row > 0),
    CONSTRAINT chk_studios_multiplier CHECK (
        (type = 'REGULAR' AND price_multiplier = 1.00) OR
        (type = 'PREMIUM' AND price_multiplier = 1.50)
    )
) ENGINE=InnoDB;

CREATE TABLE seats (
    id         VARCHAR(50)    NOT NULL,
    studio_id  VARCHAR(50)    NOT NULL,
    code       VARCHAR(10)    NOT NULL,
    type       ENUM('REGULAR', 'SWEETBOX') NOT NULL,
    surcharge  DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT pk_seats PRIMARY KEY (id),
    CONSTRAINT uq_seats_studio_code UNIQUE (studio_id, code),
    CONSTRAINT fk_seats_studio
        FOREIGN KEY (studio_id) REFERENCES studios (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_seats_surcharge_non_negative CHECK (surcharge >= 0)
) ENGINE=InnoDB;

CREATE TABLE schedules (
    id          VARCHAR(50)    NOT NULL,
    film_id     VARCHAR(50)    NOT NULL,
    studio_id   VARCHAR(50)    NOT NULL,
    show_time   DATETIME       NOT NULL,
    base_price  DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_schedules PRIMARY KEY (id),
    CONSTRAINT fk_schedules_film
        FOREIGN KEY (film_id) REFERENCES films (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedules_studio
        FOREIGN KEY (studio_id) REFERENCES studios (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_schedules_base_price CHECK (base_price >= 0)
) ENGINE=InnoDB;

CREATE TABLE vouchers (
    code          VARCHAR(40)    NOT NULL,
    type          ENUM('PERCENTAGE', 'FIXED') NOT NULL,
    min_spend     DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    active        BOOLEAN        NOT NULL DEFAULT TRUE,
    percent       DECIMAL(5, 2)  NULL,
    max_discount  DECIMAL(12, 2) NULL,
    amount        DECIMAL(12, 2) NULL,
    CONSTRAINT pk_vouchers PRIMARY KEY (code),
    CONSTRAINT chk_vouchers_min_spend CHECK (min_spend >= 0)
) ENGINE=InnoDB;

CREATE TABLE bookings (
    code          VARCHAR(50)    NOT NULL,
    customer_id   VARCHAR(50)    NOT NULL,
    schedule_id   VARCHAR(50)    NOT NULL,
    voucher_code  VARCHAR(40)    NULL,
    status        ENUM('PENDING', 'CANCELLED', 'PAID') NOT NULL DEFAULT 'PENDING',
    subtotal      DECIMAL(12, 2) NOT NULL,
    discount      DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total         DECIMAL(12, 2) NOT NULL,
    created_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_bookings PRIMARY KEY (code),
    CONSTRAINT fk_bookings_customer
        FOREIGN KEY (customer_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_schedule
        FOREIGN KEY (schedule_id) REFERENCES schedules (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_voucher
        FOREIGN KEY (voucher_code) REFERENCES vouchers (code)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_bookings_amounts CHECK (subtotal >= 0 AND discount >= 0 AND total >= 0)
) ENGINE=InnoDB;

CREATE TABLE booking_seats (
    booking_code  VARCHAR(50) NOT NULL,
    seat_id       VARCHAR(50) NOT NULL,
    CONSTRAINT pk_booking_seats PRIMARY KEY (booking_code, seat_id),
    CONSTRAINT fk_booking_seats_booking
        FOREIGN KEY (booking_code) REFERENCES bookings (code)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_booking_seats_seat
        FOREIGN KEY (seat_id) REFERENCES seats (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE payments (
    payment_id           VARCHAR(60)    NOT NULL,
    booking_id           VARCHAR(50)    NOT NULL,
    amount               DECIMAL(12, 2) NOT NULL,
    status               ENUM('SUCCESS', 'FAILED') NOT NULL,
    method               VARCHAR(30)    NOT NULL,
    paid_at              DATETIME       NULL,
    success_booking_key  VARCHAR(50)
        GENERATED ALWAYS AS (CASE WHEN status = 'SUCCESS' THEN booking_id ELSE NULL END) STORED,
    CONSTRAINT pk_payments PRIMARY KEY (payment_id),
    CONSTRAINT uq_payments_one_success_per_booking UNIQUE (success_booking_key),
    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id) REFERENCES bookings (code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_payments_amount CHECK (amount >= 0)
) ENGINE=InnoDB;

CREATE INDEX idx_payments_booking_id ON payments (booking_id);
CREATE INDEX idx_payments_status ON payments (status);
CREATE INDEX idx_bookings_customer_status ON bookings (customer_id, status);
CREATE INDEX idx_schedules_film_showtime ON schedules (film_id, show_time);

INSERT INTO users (id, name, email, password, role, wallet_balance) VALUES
('ADM-001', 'Admin Cinetix',   'admin@cinetix.id', 'admin123',    'ADMIN',         0.00);

-- Films
INSERT INTO films (id, title, genre, duration_minutes, synopsis, age_rating, status) VALUES
('FLM-001', 'Laskar Langit',      'Drama',   125, 'Kisah perjuangan sekelompok pelajar mengejar mimpi.', 'SU',  'NOW_SHOWING'),
('FLM-002', 'Misteri Kota Tua',   'Mystery', 110, 'Detektif muda memecahkan teka-teki di bangunan bersejarah.', 'R13', 'NOW_SHOWING'),
('FLM-003', 'Orbit Nusantara',    'Sci-Fi',  140, 'Misi luar angkasa pertama Indonesia ke orbit rendah.', 'R13', 'COMING_SOON');

-- Cinemas
INSERT INTO cinemas (id, chain_name, branch_name, city) VALUES
('CIN-001', 'Cinetix XXI', 'Cinetix Mall Bandung', 'Bandung'),
('CIN-002', 'Cinetix Premiere', 'Cinetix Grand Jakarta', 'Jakarta');

-- Studios
INSERT INTO studios (id, cinema_id, name, type, `rows`, seats_per_row, price_multiplier, screen_type, sweetbox_rows) VALUES
('STD-001', 'CIN-001', 'Studio 1', 'REGULAR', 5, 6, 1.00, NULL,    NULL),
('STD-002', 'CIN-001', 'Studio 2', 'PREMIUM', 4, 6, 1.50, 'IMAX',     1),
('STD-003', 'CIN-002', 'Studio 1', 'REGULAR', 5, 6, 1.00, NULL,    NULL);

-- Seats
INSERT INTO seats (id, studio_id, code, type, surcharge) VALUES
('SEAT-101', 'STD-001', 'A1', 'REGULAR',      0.00),
('SEAT-102', 'STD-001', 'A2', 'REGULAR',      0.00),
('SEAT-103', 'STD-001', 'A3', 'REGULAR',      0.00),
('SEAT-104', 'STD-001', 'B1', 'REGULAR',      0.00),
('SEAT-105', 'STD-001', 'B2', 'REGULAR',      0.00),
('SEAT-201', 'STD-002', 'A1', 'REGULAR',      0.00),
('SEAT-202', 'STD-002', 'A2', 'REGULAR',      0.00),
('SEAT-203', 'STD-002', 'D1', 'SWEETBOX', 20000.00),
('SEAT-204', 'STD-002', 'D2', 'SWEETBOX', 20000.00);

-- Schedules
INSERT INTO schedules (id, film_id, studio_id, show_time, base_price) VALUES
('SCH-001', 'FLM-001', 'STD-001', '2026-12-31 14:00:00', 50000.00),
('SCH-002', 'FLM-002', 'STD-002', '2026-12-31 19:00:00', 60000.00);

-- Vouchers
INSERT INTO vouchers (code, type, min_spend, active, percent, max_discount, amount) VALUES
('HEMAT10', 'PERCENTAGE',  50000.00, TRUE,  10.00, 20000.00,     NULL),
('POTONG15', 'FIXED',     100000.00, TRUE,   NULL,     NULL, 15000.00);

-- Bookings
INSERT INTO bookings (code, customer_id, schedule_id, voucher_code, status, subtotal, discount, total, created_at) VALUES
('BKG-001', 'USR-001', 'SCH-001', 'HEMAT10', 'PENDING',   100000.00, 10000.00,  90000.00, '2026-12-30 10:00:00'),
('BKG-002', 'USR-002', 'SCH-002', NULL,      'PENDING',   110000.00,     0.00, 110000.00, '2026-12-30 10:15:00'),
('BKG-003', 'USR-001', 'SCH-001', NULL,      'PAID',      100000.00,     0.00, 100000.00, '2026-12-29 18:00:00'),
('BKG-004', 'USR-001', 'SCH-001', NULL,      'CANCELLED',  50000.00,     0.00,  50000.00, '2026-12-29 15:00:00');

-- Booking Seats
INSERT INTO booking_seats (booking_code, seat_id) VALUES
('BKG-001', 'SEAT-101'),
('BKG-001', 'SEAT-102'),
('BKG-002', 'SEAT-203'),
('BKG-003', 'SEAT-104'),
('BKG-003', 'SEAT-105'),
('BKG-004', 'SEAT-103');

-- Payments 
INSERT INTO payments (payment_id, booking_id, amount, status, method, paid_at) VALUES
('PAY-SEED-001', 'BKG-003', 100000.00, 'SUCCESS', 'E-Wallet', '2026-12-29 18:05:00'),
('PAY-SEED-002', 'BKG-002', 110000.00, 'FAILED',  'E-Wallet', '2026-12-30 10:20:00');

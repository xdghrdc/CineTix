-- ==========================================================
-- CineTix Database Schema — Modul Katalog Film, Bioskop & Studio (Shabrina/Sasa)
-- Tabel yang dikelola modul ini (sesuai ERD tim):
--   cinemas(id, name, city, address)
--   films(id, title, genre, duration_minutes, age_rating, status, poster_url, synopsis)
--   studios(id, cinema_id, name, studio_type, capacity)
-- Catatan relasi ke modul teman (Jadwal & Kursi):
--   Kolom studios.id dirujuk sebagai FK oleh tabel seats.studio_id dan schedules.studio_id
--   (tabel seats & schedules dibuat pada script SQL modul Jadwal & Kursi).
-- ==========================================================

CREATE DATABASE IF NOT EXISTS cinetix
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cinetix;

CREATE TABLE IF NOT EXISTS cinemas (
    id      VARCHAR(20)  NOT NULL,
    name    VARCHAR(100) NOT NULL,
    city    VARCHAR(60)  NOT NULL,
    address VARCHAR(255) NOT NULL DEFAULT '',
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS films (
    id               VARCHAR(20)  NOT NULL,
    title            VARCHAR(150) NOT NULL,
    genre            VARCHAR(100) NOT NULL,
    duration_minutes INT          NOT NULL,
    age_rating       ENUM('SU', 'R13', 'D17', 'D21') NOT NULL,
    status           ENUM('NOW_SHOWING', 'COMING_SOON') NOT NULL,
    poster_url       VARCHAR(500) NOT NULL DEFAULT '',
    synopsis         TEXT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_film_duration CHECK (duration_minutes > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS studios (
    id          VARCHAR(20) NOT NULL,
    cinema_id   VARCHAR(20) NOT NULL,
    name        VARCHAR(60) NOT NULL,
    studio_type ENUM('REGULAR', 'PREMIUM') NOT NULL,
    capacity    INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_studios_cinema
        FOREIGN KEY (cinema_id) REFERENCES cinemas(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_studio_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

-- ==========================================================
-- SEED DATA AWAL (Opsional untuk demonstrasi & pengujian)
-- ==========================================================

INSERT INTO cinemas (id, name, city, address) VALUES
    ('CIN-001', 'CineTix Paris Van Java', 'Bandung', 'Jl. Sukajadi No. 131-139, Bandung'),
    ('CIN-002', 'CineTix Trans Studio Mall', 'Bandung', 'Jl. Gatot Subroto No. 289, Bandung'),
    ('CIN-003', 'CineTix Grand Indonesia', 'Jakarta', 'Jl. M.H. Thamrin No. 1, Jakarta Pusat')
ON DUPLICATE KEY UPDATE
    name = VALUES(name), city = VALUES(city), address = VALUES(address);

INSERT INTO studios (id, cinema_id, name, studio_type, capacity) VALUES
    ('STD-001', 'CIN-001', 'Studio 1', 'REGULAR', 60),
    ('STD-002', 'CIN-001', 'Studio 2 IMAX', 'PREMIUM', 40),
    ('STD-003', 'CIN-002', 'Studio 1', 'REGULAR', 50),
    ('STD-004', 'CIN-002', 'Studio 2 Premiere', 'PREMIUM', 32),
    ('STD-005', 'CIN-003', 'Studio 1', 'REGULAR', 60),
    ('STD-006', 'CIN-003', 'Studio 2 Dolby', 'PREMIUM', 40)
ON DUPLICATE KEY UPDATE
    cinema_id = VALUES(cinema_id), name = VALUES(name),
    studio_type = VALUES(studio_type), capacity = VALUES(capacity);

INSERT INTO films (id, title, genre, duration_minutes, age_rating, status, poster_url, synopsis) VALUES
    ('FLM-001', 'Laskar Pelangi', 'Drama', 125, 'SU', 'NOW_SHOWING', '',
     'Kisah inspiratif sepuluh anak di Pulau Belitung yang berjuang mengejar pendidikan meski di tengah keterbatasan.'),
    ('FLM-002', 'Dune: Part Two', 'Sci-Fi, Adventure', 166, 'R13', 'NOW_SHOWING', '',
     'Paul Atreides bersatu dengan Chani dan bangsa Fremen untuk membalas konspirasi yang menghancurkan keluarganya.'),
    ('FLM-003', 'Jumbo', 'Animation, Family', 102, 'SU', 'NOW_SHOWING', '',
     'Petualangan hangat Don dan teman-temannya dalam mewujudkan pertunjukan impian penuh keberanian dan persahabatan.'),
    ('FLM-004', 'Pengabdi Setan 2: Communion', 'Horror', 119, 'D17', 'NOW_SHOWING', '',
     'Sebuah keluarga pindah ke rumah susun demi keamanan, namun segera menyadari bahaya baru yang mengintai saat badai.'),
    ('FLM-005', 'Interstellar: Odyssey', 'Sci-Fi, Drama', 169, 'R13', 'COMING_SOON', '',
     'Sekelompok penjelajah antariksa melewati lubang cacing demi mencari masa depan baru bagi umat manusia.'),
    ('FLM-006', 'Sore: Istri dari Masa Depan', 'Romance, Fantasy', 115, 'D17', 'COMING_SOON', '',
     'Seorang pria dikejutkan oleh kehadiran perempuan misterius yang mengaku datang dari masa depan untuk mengubah hidupnya.')
ON DUPLICATE KEY UPDATE
    title = VALUES(title), genre = VALUES(genre), duration_minutes = VALUES(duration_minutes),
    age_rating = VALUES(age_rating), status = VALUES(status),
    poster_url = VALUES(poster_url), synopsis = VALUES(synopsis);

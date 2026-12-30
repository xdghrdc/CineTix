-- Modul 3: tabel kursi dan jadwal (sesuai ERD CineTix)
CREATE DATABASE IF NOT EXISTS cinetix;
USE cinetix;

CREATE TABLE IF NOT EXISTS seats (
    id        VARCHAR(10) PRIMARY KEY,
    studio_id VARCHAR(10) NOT NULL,
    seat_code VARCHAR(5)  NOT NULL,
    seat_type ENUM('REGULAR','SWEETBOX') NOT NULL DEFAULT 'REGULAR',
    UNIQUE (studio_id, seat_code)
);

CREATE TABLE IF NOT EXISTS schedules (
    id         VARCHAR(10) PRIMARY KEY,
    film_id    VARCHAR(10) NOT NULL,
    studio_id  VARCHAR(10) NOT NULL,
    show_date  DATE NOT NULL,
    show_time  TIME NOT NULL,
    base_price DECIMAL(10,2) NOT NULL,
    UNIQUE (studio_id, show_date, show_time)
);

-- Kursi studio ST1: 134 kursi. Baris A-I regular (14 kursi), baris J sweetbox (8 kursi)
-- Kalau sebelumnya sudah import versi lama (khusus database latihan), aktifkan baris ini:
-- DELETE FROM seats WHERE studio_id = 'ST1';
INSERT INTO seats (id, studio_id, seat_code, seat_type) VALUES
-- Baris A
('K001','ST1','A1','REGULAR'), ('K002','ST1','A2','REGULAR'),
('K003','ST1','A3','REGULAR'), ('K004','ST1','A4','REGULAR'),
('K005','ST1','A5','REGULAR'), ('K006','ST1','A6','REGULAR'),
('K007','ST1','A7','REGULAR'), ('K008','ST1','A8','REGULAR'),
('K009','ST1','A9','REGULAR'), ('K010','ST1','A10','REGULAR'),
('K011','ST1','A11','REGULAR'), ('K012','ST1','A12','REGULAR'),
('K013','ST1','A13','REGULAR'), ('K014','ST1','A14','REGULAR'),
-- Baris B
('K015','ST1','B1','REGULAR'), ('K016','ST1','B2','REGULAR'),
('K017','ST1','B3','REGULAR'), ('K018','ST1','B4','REGULAR'),
('K019','ST1','B5','REGULAR'), ('K020','ST1','B6','REGULAR'),
('K021','ST1','B7','REGULAR'), ('K022','ST1','B8','REGULAR'),
('K023','ST1','B9','REGULAR'), ('K024','ST1','B10','REGULAR'),
('K025','ST1','B11','REGULAR'), ('K026','ST1','B12','REGULAR'),
('K027','ST1','B13','REGULAR'), ('K028','ST1','B14','REGULAR'),
-- Baris C
('K029','ST1','C1','REGULAR'), ('K030','ST1','C2','REGULAR'),
('K031','ST1','C3','REGULAR'), ('K032','ST1','C4','REGULAR'),
('K033','ST1','C5','REGULAR'), ('K034','ST1','C6','REGULAR'),
('K035','ST1','C7','REGULAR'), ('K036','ST1','C8','REGULAR'),
('K037','ST1','C9','REGULAR'), ('K038','ST1','C10','REGULAR'),
('K039','ST1','C11','REGULAR'), ('K040','ST1','C12','REGULAR'),
('K041','ST1','C13','REGULAR'), ('K042','ST1','C14','REGULAR'),
-- Baris D
('K043','ST1','D1','REGULAR'), ('K044','ST1','D2','REGULAR'),
('K045','ST1','D3','REGULAR'), ('K046','ST1','D4','REGULAR'),
('K047','ST1','D5','REGULAR'), ('K048','ST1','D6','REGULAR'),
('K049','ST1','D7','REGULAR'), ('K050','ST1','D8','REGULAR'),
('K051','ST1','D9','REGULAR'), ('K052','ST1','D10','REGULAR'),
('K053','ST1','D11','REGULAR'), ('K054','ST1','D12','REGULAR'),
('K055','ST1','D13','REGULAR'), ('K056','ST1','D14','REGULAR'),
-- Baris E
('K057','ST1','E1','REGULAR'), ('K058','ST1','E2','REGULAR'),
('K059','ST1','E3','REGULAR'), ('K060','ST1','E4','REGULAR'),
('K061','ST1','E5','REGULAR'), ('K062','ST1','E6','REGULAR'),
('K063','ST1','E7','REGULAR'), ('K064','ST1','E8','REGULAR'),
('K065','ST1','E9','REGULAR'), ('K066','ST1','E10','REGULAR'),
('K067','ST1','E11','REGULAR'), ('K068','ST1','E12','REGULAR'),
('K069','ST1','E13','REGULAR'), ('K070','ST1','E14','REGULAR'),
-- Baris F
('K071','ST1','F1','REGULAR'), ('K072','ST1','F2','REGULAR'),
('K073','ST1','F3','REGULAR'), ('K074','ST1','F4','REGULAR'),
('K075','ST1','F5','REGULAR'), ('K076','ST1','F6','REGULAR'),
('K077','ST1','F7','REGULAR'), ('K078','ST1','F8','REGULAR'),
('K079','ST1','F9','REGULAR'), ('K080','ST1','F10','REGULAR'),
('K081','ST1','F11','REGULAR'), ('K082','ST1','F12','REGULAR'),
('K083','ST1','F13','REGULAR'), ('K084','ST1','F14','REGULAR'),
-- Baris G
('K085','ST1','G1','REGULAR'), ('K086','ST1','G2','REGULAR'),
('K087','ST1','G3','REGULAR'), ('K088','ST1','G4','REGULAR'),
('K089','ST1','G5','REGULAR'), ('K090','ST1','G6','REGULAR'),
('K091','ST1','G7','REGULAR'), ('K092','ST1','G8','REGULAR'),
('K093','ST1','G9','REGULAR'), ('K094','ST1','G10','REGULAR'),
('K095','ST1','G11','REGULAR'), ('K096','ST1','G12','REGULAR'),
('K097','ST1','G13','REGULAR'), ('K098','ST1','G14','REGULAR'),
-- Baris H
('K099','ST1','H1','REGULAR'), ('K100','ST1','H2','REGULAR'),
('K101','ST1','H3','REGULAR'), ('K102','ST1','H4','REGULAR'),
('K103','ST1','H5','REGULAR'), ('K104','ST1','H6','REGULAR'),
('K105','ST1','H7','REGULAR'), ('K106','ST1','H8','REGULAR'),
('K107','ST1','H9','REGULAR'), ('K108','ST1','H10','REGULAR'),
('K109','ST1','H11','REGULAR'), ('K110','ST1','H12','REGULAR'),
('K111','ST1','H13','REGULAR'), ('K112','ST1','H14','REGULAR'),
-- Baris I
('K113','ST1','I1','REGULAR'), ('K114','ST1','I2','REGULAR'),
('K115','ST1','I3','REGULAR'), ('K116','ST1','I4','REGULAR'),
('K117','ST1','I5','REGULAR'), ('K118','ST1','I6','REGULAR'),
('K119','ST1','I7','REGULAR'), ('K120','ST1','I8','REGULAR'),
('K121','ST1','I9','REGULAR'), ('K122','ST1','I10','REGULAR'),
('K123','ST1','I11','REGULAR'), ('K124','ST1','I12','REGULAR'),
('K125','ST1','I13','REGULAR'), ('K126','ST1','I14','REGULAR'),
-- Baris J
('K127','ST1','J1','SWEETBOX'), ('K128','ST1','J2','SWEETBOX'),
('K129','ST1','J3','SWEETBOX'), ('K130','ST1','J4','SWEETBOX'),
('K131','ST1','J5','SWEETBOX'), ('K132','ST1','J6','SWEETBOX'),
('K133','ST1','J7','SWEETBOX'), ('K134','ST1','J8','SWEETBOX');

-- Contoh jadwal film F1 untuk 1 dan 2 hari ke depan
INSERT IGNORE INTO schedules (id, film_id, studio_id, show_date, show_time, base_price) VALUES
('JD001','F1','ST1', CURDATE() + INTERVAL 1 DAY, '10:00', 40000),
('JD002','F1','ST1', CURDATE() + INTERVAL 1 DAY, '13:00', 40000),
('JD003','F1','ST1', CURDATE() + INTERVAL 2 DAY, '19:00', 45000);

-- Jalankan SETELAH tabel films dan studios dari teman sudah ada
-- (tipe kolom id mereka harus sama: VARCHAR(10))
-- ALTER TABLE seats ADD FOREIGN KEY (studio_id) REFERENCES studios(id);
-- ALTER TABLE schedules ADD FOREIGN KEY (film_id) REFERENCES films(id);
-- ALTER TABLE schedules ADD FOREIGN KEY (studio_id) REFERENCES studios(id);

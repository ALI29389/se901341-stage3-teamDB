-- Five-a-Side Football Pitch Booking System (Idea 10)
-- Team DB - Software Engineering 901341 - Stage 4 (final)
-- MySQL database with 4 tables (same as our Stage 2 ER Diagram)
-- How to use: open phpMyAdmin (XAMPP) > Import > choose this file > Go

DROP DATABASE IF EXISTS pitch_booking;
CREATE DATABASE pitch_booking CHARACTER SET utf8mb4;
USE pitch_booking;

-- 1) Users: players and the admin
CREATE TABLE Users (
    user_id   INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL,              -- SHA-256 of the password, not the real password
    role      ENUM('Admin', 'Player') NOT NULL DEFAULT 'Player'
);

-- 2) Pitches: the football pitches
CREATE TABLE Pitches (
    pitch_id       INT AUTO_INCREMENT PRIMARY KEY,
    pitch_name     VARCHAR(50) NOT NULL UNIQUE,
    pitch_type     ENUM('Indoor', 'Outdoor') NOT NULL,
    price_per_hour DECIMAL(6,2) NOT NULL CHECK (price_per_hour > 0),
    status         ENUM('Available', 'Maintenance') NOT NULL DEFAULT 'Available'
);

-- 3) Time_Slots: every slot is one hour
--    start_time is UNIQUE so the same hour can't be added two times
CREATE TABLE Time_Slots (
    slot_id    INT AUTO_INCREMENT PRIMARY KEY,
    start_time TIME NOT NULL UNIQUE,
    end_time   TIME NOT NULL
);

-- 4) Bookings: connects the user, the pitch and the hour (1:N with each table)
CREATE TABLE Bookings (
    booking_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    pitch_id     INT NOT NULL,
    slot_id      INT NOT NULL,
    booking_date DATE NOT NULL,
    status       ENUM('Confirmed', 'Cancelled') NOT NULL DEFAULT 'Confirmed',
    FOREIGN KEY (user_id)  REFERENCES Users(user_id),
    FOREIGN KEY (pitch_id) REFERENCES Pitches(pitch_id),
    FOREIGN KEY (slot_id)  REFERENCES Time_Slots(slot_id),
    INDEX idx_pitch_date (pitch_id, booking_date)
);

-- ---------------- Test data ----------------

-- passwords: admin123 / ali123 / omar123 / ahmad123
INSERT INTO Users (full_name, username, password, role) VALUES
('Pitch Admin',  'admin', SHA2('admin123', 256), 'Admin'),
('Ali Mohammad', 'ali',   SHA2('ali123', 256),   'Player'),
('Omar Khaled',  'omar',  SHA2('omar123', 256),  'Player'),
('Ahmad Saleh',  'ahmad', SHA2('ahmad123', 256), 'Player');

INSERT INTO Pitches (pitch_name, pitch_type, price_per_hour, status) VALUES
('Pitch 1', 'Outdoor', 30.00, 'Available'),
('Pitch 2', 'Outdoor', 30.00, 'Available'),
('Pitch 3', 'Indoor',  35.00, 'Available'),
('Pitch 4', 'Indoor',  35.00, 'Maintenance');

-- from 4 PM to 12 AM
INSERT INTO Time_Slots (start_time, end_time) VALUES
('16:00:00', '17:00:00'),
('17:00:00', '18:00:00'),
('18:00:00', '19:00:00'),
('19:00:00', '20:00:00'),
('20:00:00', '21:00:00'),
('21:00:00', '22:00:00'),
('22:00:00', '23:00:00'),
('23:00:00', '00:00:00');

-- some bookings for tomorrow and the day after, so the pages are not empty
INSERT INTO Bookings (user_id, pitch_id, slot_id, booking_date, status) VALUES
(2, 2, 4, CURDATE() + INTERVAL 1 DAY, 'Confirmed'),
(3, 2, 1, CURDATE() + INTERVAL 1 DAY, 'Confirmed'),
(4, 1, 5, CURDATE() + INTERVAL 1 DAY, 'Confirmed'),
(3, 1, 6, CURDATE() + INTERVAL 1 DAY, 'Cancelled'),
(4, 3, 2, CURDATE() + INTERVAL 2 DAY, 'Confirmed'),
(2, 1, 6, CURDATE() + INTERVAL 3 DAY, 'Confirmed');

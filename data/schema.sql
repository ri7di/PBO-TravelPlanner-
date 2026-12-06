-- Smart Travel Planner (D20) - skema MySQL 8
-- Jalankan: mysql -u root -p < schema.sql

CREATE DATABASE IF NOT EXISTS travel_planner
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE travel_planner;

-- Urutan DROP: tabel anak dulu
DROP TABLE IF EXISTS itinerary_activity;
DROP TABLE IF EXISTS itinerary_day;
DROP TABLE IF EXISTS trip_plan;
DROP TABLE IF EXISTS traveler_preference;
DROP TABLE IF EXISTS traveler;
DROP TABLE IF EXISTS activity;
DROP TABLE IF EXISTS accommodation;
DROP TABLE IF EXISTS transportation;
DROP TABLE IF EXISTS destination;

CREATE TABLE destination (
  id   VARCHAR(20)  PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  city VARCHAR(100) NOT NULL
);

CREATE TABLE activity (
  id             VARCHAR(20)  PRIMARY KEY,
  destination_id VARCHAR(20)  NOT NULL,
  name           VARCHAR(100) NOT NULL,
  category       ENUM('ALAM','BUDAYA','KULINER','BELANJA','PETUALANGAN') NOT NULL,
  price          DECIMAL(12,2) NOT NULL CHECK (price >= 0),
  duration_hours INT NOT NULL CHECK (duration_hours > 0),
  FOREIGN KEY (destination_id) REFERENCES destination(id)
);

-- Single table inheritance: kolom type menentukan subclass
CREATE TABLE transportation (
  id            VARCHAR(20)  PRIMARY KEY,
  type          ENUM('FLIGHT','TRAIN','BUS') NOT NULL,
  name          VARCHAR(100) NOT NULL,
  origin        VARCHAR(100) NOT NULL,
  destination   VARCHAR(100) NOT NULL,
  base_price    DECIMAL(12,2) NOT NULL CHECK (base_price >= 0),
  departure     DATETIME NOT NULL,
  airline       VARCHAR(100) NULL,   -- Flight
  baggage_fee   DECIMAL(12,2) NULL,  -- Flight
  travel_class  VARCHAR(30)  NULL,   -- Train
  operator_name VARCHAR(100) NULL    -- Bus
);

CREATE TABLE accommodation (
  id                 VARCHAR(20)  PRIMARY KEY,
  type               ENUM('HOTEL','HOSTEL') NOT NULL,
  name               VARCHAR(100) NOT NULL,
  city               VARCHAR(100) NOT NULL,
  price_per_night    DECIMAL(12,2) NOT NULL CHECK (price_per_night >= 0),
  rating             DECIMAL(2,1) NOT NULL,
  breakfast_included BOOLEAN NULL,        -- Hotel
  breakfast_fee      DECIMAL(12,2) NULL,  -- Hotel
  beds_per_room      INT NULL             -- Hostel
);

CREATE TABLE traveler (
  id   VARCHAR(20)  PRIMARY KEY,
  name VARCHAR(100) NOT NULL
);

CREATE TABLE traveler_preference (
  traveler_id VARCHAR(20) NOT NULL,
  category    ENUM('ALAM','BUDAYA','KULINER','BELANJA','PETUALANGAN') NOT NULL,
  PRIMARY KEY (traveler_id, category),
  FOREIGN KEY (traveler_id) REFERENCES traveler(id) ON DELETE CASCADE
);

CREATE TABLE trip_plan (
  id                VARCHAR(20) PRIMARY KEY,
  traveler_id       VARCHAR(20) NOT NULL,
  destination_id    VARCHAR(20) NOT NULL,
  transportation_id VARCHAR(20) NOT NULL,
  accommodation_id  VARCHAR(20) NOT NULL,
  people            INT NOT NULL CHECK (people >= 1),
  nights            INT NOT NULL CHECK (nights >= 1),
  round_trip        BOOLEAN NOT NULL DEFAULT TRUE,
  budget_total      DECIMAL(14,2) NOT NULL CHECK (budget_total > 0),
  budget_spent      DECIMAL(14,2) NOT NULL DEFAULT 0,
  status            ENUM('DRAFT','DIKONFIRMASI','PERLU_TINJAU') NOT NULL DEFAULT 'DRAFT',
  FOREIGN KEY (traveler_id)       REFERENCES traveler(id),
  FOREIGN KEY (destination_id)    REFERENCES destination(id),
  FOREIGN KEY (transportation_id) REFERENCES transportation(id),
  FOREIGN KEY (accommodation_id)  REFERENCES accommodation(id)
);

-- Composition: hari itinerari ikut terhapus bersama rencananya
CREATE TABLE itinerary_day (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  plan_id    VARCHAR(20) NOT NULL,
  day_number INT NOT NULL,
  UNIQUE (plan_id, day_number),
  FOREIGN KEY (plan_id) REFERENCES trip_plan(id) ON DELETE CASCADE
);

CREATE TABLE itinerary_activity (
  day_id      INT NOT NULL,
  activity_id VARCHAR(20) NOT NULL,
  PRIMARY KEY (day_id, activity_id),
  FOREIGN KEY (day_id)      REFERENCES itinerary_day(id) ON DELETE CASCADE,
  FOREIGN KEY (activity_id) REFERENCES activity(id)
);

-- ===== Data awal (contoh, tambahkan sesuai spec) =====
INSERT INTO destination VALUES
 ('D01','Yogyakarta','Yogyakarta'),
 ('D02','Bali','Denpasar'),
 ('D03','Bandung','Bandung'),
 ('D04','Labuan Bajo','Labuan Bajo');

INSERT INTO activity VALUES
 ('A01','D01','Candi Borobudur','BUDAYA',50000,4),
 ('A02','D01','Kuliner Malioboro','KULINER',75000,2),
 ('A03','D01','Gunung Merapi Jeep','PETUALANGAN',350000,4),
 ('A04','D01','Belanja Batik','BELANJA',100000,2),
 ('A05','D02','Pantai Kuta','ALAM',0,3),
 ('A06','D02','Tari Kecak Uluwatu','BUDAYA',150000,2),
 ('A07','D02','Surfing Class','PETUALANGAN',300000,3),
 ('A08','D02','Kuliner Jimbaran','KULINER',200000,2);

INSERT INTO transportation VALUES
 ('T01','FLIGHT','Garuda GA-210','Bandung','Yogyakarta',900000,'2026-12-20 08:00:00','Garuda',150000,NULL,NULL),
 ('T02','TRAIN','KA Lodaya','Bandung','Yogyakarta',350000,'2026-12-20 07:00:00',NULL,NULL,'EKSEKUTIF',NULL),
 ('T03','BUS','Primajasa','Bandung','Yogyakarta',200000,'2026-12-20 20:00:00',NULL,NULL,NULL,'Primajasa');

INSERT INTO accommodation VALUES
 ('H01','HOTEL','Hotel Malioboro','Yogyakarta',450000,4.3,FALSE,50000,NULL),
 ('H02','HOSTEL','Jogja Backpacker','Yogyakarta',120000,4.0,NULL,NULL,6);

INSERT INTO traveler VALUES ('U01','Contoh Traveler');
INSERT INTO traveler_preference VALUES ('U01','BUDAYA'),('U01','KULINER');

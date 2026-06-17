-- ─────────────────────────────────────────────────────────────────────────────
-- Veylone Journeys — Database Setup & Admin Queries
-- Run this in MySQL Workbench or CLI: mysql -u root -p < veylone_db.sql
-- ─────────────────────────────────────────────────────────────────────────────

-- 1. Create database (if not exists)
CREATE DATABASE IF NOT EXISTS veylone_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE veylone_db;

-- ─────────────────────────────────────────────────────────────────────────────
-- 2. Reviews Table
--    (Spring Boot will also auto-create this via ddl-auto=update,
--     but run this if you want to create it manually first)
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS reviews (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100)  NOT NULL,
  country     VARCHAR(100)  DEFAULT 'Traveller',
  flag        VARCHAR(10)   DEFAULT '🌍',
  rating      INT           NOT NULL CHECK (rating BETWEEN 1 AND 5),
  text        TEXT          NOT NULL,
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approved    TINYINT(1)    NOT NULL DEFAULT 1,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ─────────────────────────────────────────────────────────────────────────────
-- 3. Inquiries Table (Welcome Modal — tourist registrations)
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS inquiries (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  name        VARCHAR(150),
  country     VARCHAR(100),
  whatsapp    VARCHAR(50),
  passport    VARCHAR(50),
  email       VARCHAR(150),
  days        INT           DEFAULT 0,
  status      VARCHAR(50)   DEFAULT 'PENDING',
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ─────────────────────────────────────────────────────────────────────────────
-- ADMIN QUERIES — paste these into MySQL Workbench / IntelliJ DB console
-- ─────────────────────────────────────────────────────────────────────────────

-- ① View ALL welcomed tourists (all submitted reviews, newest first)
SELECT
  id,
  name,
  country,
  flag,
  rating,
  LEFT(text, 120)   AS review_preview,
  created_at,
  approved
FROM reviews
ORDER BY created_at DESC;


-- ② View only APPROVED (publicly visible) reviews
SELECT
  id,
  name,
  country,
  rating,
  LEFT(text, 120)   AS review_preview,
  created_at
FROM reviews
WHERE approved = 1
ORDER BY created_at DESC;


-- ③ View PENDING (not yet approved) reviews
SELECT *
FROM reviews
WHERE approved = 0
ORDER BY created_at DESC;


-- ④ Total count + average rating
SELECT
  COUNT(*)            AS total_reviews,
  ROUND(AVG(rating), 2) AS average_rating,
  SUM(rating = 5)     AS five_star,
  SUM(rating = 4)     AS four_star,
  SUM(rating = 3)     AS three_star,
  SUM(rating <= 2)    AS low_rating
FROM reviews
WHERE approved = 1;


-- ⑤ Reviews by country (which countries are your tourists from?)
SELECT
  country,
  COUNT(*)              AS review_count,
  ROUND(AVG(rating), 2) AS avg_rating
FROM reviews
WHERE approved = 1
GROUP BY country
ORDER BY review_count DESC;


-- ⑥ Reviews this month
SELECT *
FROM reviews
WHERE YEAR(created_at)  = YEAR(CURDATE())
  AND MONTH(created_at) = MONTH(CURDATE())
ORDER BY created_at DESC;


-- ⑦ Approve a specific review (replace 1 with the actual id)
UPDATE reviews SET approved = 1 WHERE id = 1;


-- ⑧ Delete a review (replace 1 with the actual id)
DELETE FROM reviews WHERE id = 1;

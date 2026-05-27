-- Database setup for Event Management System

CREATE DATABASE IF NOT EXISTS event_management_db;
USE event_management_db;

-- 1. admin table
CREATE TABLE IF NOT EXISTS admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
);

-- 2. events table
CREATE TABLE IF NOT EXISTS events (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    date DATE NOT NULL,
    time TIME NOT NULL,
    location VARCHAR(150) NOT NULL
);

-- 3. users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    food_category VARCHAR(20) NOT NULL,
    event_id INT NOT NULL,
    reminder_sent BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE
);

-- Seed default admin account (username: admin, password: admin123)
-- Using INSERT IGNORE or checking if it exists to prevent duplicate key errors on repeated runs
INSERT INTO admin (username, password)
SELECT 'Suman', '346808'
WHERE NOT EXISTS (
    SELECT 1 FROM admin WHERE username = 'Suman'
);

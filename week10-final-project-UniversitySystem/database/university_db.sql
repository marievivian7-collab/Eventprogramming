-- ============================================================
-- University Management System - database script (Phase 1)
-- Run this in MySQL Workbench (or: mysql -u root -p < university_db.sql)
-- ============================================================

CREATE DATABASE IF NOT EXISTS university_db;
USE university_db;

-- Table 1: Programs (Degrees offered)
CREATE TABLE IF NOT EXISTS programs (
    program_id INT AUTO_INCREMENT PRIMARY KEY, -- Unique ID for the program
    program_name VARCHAR(100) NOT NULL,        -- Name of the degree
    required_units INT NOT NULL                -- How many units to graduate
);

-- Insert some sample programs
INSERT INTO programs (program_name, required_units) VALUES
('Bachelor of Computer Science', 56),
('Diploma in IT', 24);

-- Table 2: Students
CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,       -- Unique ID for the student
    registration_number VARCHAR(20) UNIQUE NOT NULL, -- School ID (e.g., S101)
    first_name VARCHAR(50) NOT NULL,                 -- First name
    last_name VARCHAR(50) NOT NULL,                  -- Last name
    email VARCHAR(100) UNIQUE NOT NULL,              -- Email address
    program_id INT,                                  -- Links student to a program
    FOREIGN KEY (program_id) REFERENCES programs(program_id) -- Database relationship
);

-- Optional sample students so the table is not empty on first run
INSERT IGNORE INTO students (registration_number, first_name, last_name, email, program_id) VALUES
('S101', 'Vivian', 'Kariuki', 'S101@riarauniversity.ac.ke', 1),
('S102', 'Brian', 'Otieno', 'S102@riarauniversity.ac.ke', 2);

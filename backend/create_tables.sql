-- Create Database
CREATE DATABASE IF NOT EXISTS eeg_pro_db;
USE eeg_pro_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Studies Table
CREATE TABLE IF NOT EXISTS studies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    creation_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Signals Table (Stores metadata about uploaded EEG files)
CREATE TABLE IF NOT EXISTS signals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    study_id INT,
    file_path VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255),
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (study_id) REFERENCES studies(id) ON DELETE CASCADE
);

-- Analysis Results Table
CREATE TABLE IF NOT EXISTS analysis_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    signal_id INT,
    channel_name VARCHAR(50),
    quality_score VARCHAR(20), -- e.g., 'GOOD', 'BAD'
    details TEXT, -- JSON or detailed string
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (signal_id) REFERENCES signals(id) ON DELETE CASCADE
);

-- Insert a dummy user for testing
INSERT INTO users (username, password_hash) 
SELECT * FROM (SELECT 'testuser', 'dummyhash') AS tmp
WHERE NOT EXISTS (
    SELECT username FROM users WHERE username = 'testuser'
) LIMIT 1;

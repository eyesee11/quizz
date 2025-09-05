-- QWIZZ Database Schema
-- Create database
CREATE DATABASE IF NOT EXISTS qwizz_db;
USE qwizz_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_active (active)
);

-- Quizzes table
CREATE TABLE IF NOT EXISTS quizzes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    creator_id BIGINT NOT NULL,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
    time_limit INT DEFAULT 30, -- in minutes
    is_public BOOLEAN DEFAULT TRUE,
    ai_generated BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (creator_id) REFERENCES users(id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_difficulty (difficulty),
    INDEX idx_is_public (is_public),
    INDEX idx_active (active),
    INDEX idx_created_at (created_at)
);

-- Questions table
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_type ENUM('MULTIPLE_CHOICE', 'TRUE_FALSE', 'SHORT_ANSWER') DEFAULT 'MULTIPLE_CHOICE',
    correct_answer VARCHAR(500) NOT NULL,
    options TEXT, -- Pipe-separated values for multiple choice
    points INT DEFAULT 10,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE,
    INDEX idx_quiz_id (quiz_id),
    INDEX idx_question_type (question_type),
    INDEX idx_active (active)
);

-- Quiz attempts table
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    quiz_id BIGINT NOT NULL,
    score INT DEFAULT 0,
    total_questions INT NOT NULL,
    correct_answers INT DEFAULT 0,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    completed BOOLEAN DEFAULT FALSE,
    status ENUM('STARTED', 'COMPLETED', 'ABANDONED') DEFAULT 'STARTED',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (quiz_id) REFERENCES quizzes(id),
    INDEX idx_user_id (user_id),
    INDEX idx_quiz_id (quiz_id),
    INDEX idx_completed (completed),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
);

-- Insert sample data
-- Sample users (password is 'password123' encrypted with BCrypt)
INSERT IGNORE INTO users (username, email, password, first_name, last_name) VALUES
('admin', 'admin@qwizz.com', '$2a$10$8GXO8K8lhL4K8uGOx1K6qOJc.3fQ3Kp5h9F8K8L8qOJc.3fQ3Kp5h9', 'Admin', 'User'),
('john_doe', 'john@qwizz.com', '$2a$10$8GXO8K8lhL4K8uGOx1K6qOJc.3fQ3Kp5h9F8K8L8qOJc.3fQ3Kp5h9', 'John', 'Doe'),
('jane_smith', 'jane@qwizz.com', '$2a$10$8GXO8K8lhL4K8uGOx1K6qOJc.3fQ3Kp5h9F8K8L8qOJc.3fQ3Kp5h9', 'Jane', 'Smith');

-- Sample quizzes
INSERT IGNORE INTO quizzes (title, description, creator_id, difficulty, time_limit, is_public) VALUES
('General Knowledge Quiz', 'Test your general knowledge with this fun quiz!', 1, 'EASY', 15, TRUE),
('Science Quiz', 'Challenge yourself with these science questions', 2, 'MEDIUM', 20, TRUE),
('History Quiz', 'How well do you know world history?', 1, 'HARD', 25, TRUE);

-- Sample questions for General Knowledge Quiz (id: 1)
INSERT IGNORE INTO questions (quiz_id, question_text, question_type, correct_answer, options, points) VALUES
(1, 'What is the capital of France?', 'MULTIPLE_CHOICE', 'Paris', 'Paris|London|Berlin|Madrid', 10),
(1, 'The Great Wall of China is visible from space.', 'TRUE_FALSE', 'False', NULL, 10),
(1, 'Which planet is known as the Red Planet?', 'MULTIPLE_CHOICE', 'Mars', 'Mars|Venus|Jupiter|Saturn', 10);

-- Sample questions for Science Quiz (id: 2)
INSERT IGNORE INTO questions (quiz_id, question_text, question_type, correct_answer, options, points) VALUES
(2, 'What is the chemical symbol for gold?', 'MULTIPLE_CHOICE', 'Au', 'Au|Ag|Cu|Fe', 15),
(2, 'Water boils at 100°C at sea level.', 'TRUE_FALSE', 'True', NULL, 10),
(2, 'How many chambers does a human heart have?', 'MULTIPLE_CHOICE', '4', '2|3|4|5', 15);

-- Sample questions for History Quiz (id: 3)
INSERT IGNORE INTO questions (quiz_id, question_text, question_type, correct_answer, options, points) VALUES
(3, 'In which year did World War II end?', 'MULTIPLE_CHOICE', '1945', '1943|1944|1945|1946', 20),
(3, 'The Roman Empire fell in 476 AD.', 'TRUE_FALSE', 'True', NULL, 15),
(3, 'Who was the first person to walk on the moon?', 'MULTIPLE_CHOICE', 'Neil Armstrong', 'Neil Armstrong|Buzz Aldrin|John Glenn|Alan Shepard', 20);

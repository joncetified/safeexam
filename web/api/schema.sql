CREATE DATABASE IF NOT EXISTS seb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE seb;

CREATE TABLE IF NOT EXISTS exam_codes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(32) NOT NULL UNIQUE,
  exit_code VARCHAR(32) NOT NULL,
  exam_title VARCHAR(150) NOT NULL,
  exam_url VARCHAR(255) NOT NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS exam_sessions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_name VARCHAR(120) NOT NULL,
  exam_code VARCHAR(32) NOT NULL,
  exam_title VARCHAR(150) NOT NULL,
  exam_url VARCHAR(255) NOT NULL,
  started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ended_at TIMESTAMP NULL DEFAULT NULL,
  status ENUM('ACTIVE', 'FINISHED') NOT NULL DEFAULT 'ACTIVE',
  INDEX idx_exam_sessions_status (status),
  INDEX idx_exam_sessions_student (student_name)
);

CREATE TABLE IF NOT EXISTS security_events (
  id INT AUTO_INCREMENT PRIMARY KEY,
  session_id INT NULL,
  student_name VARCHAR(120) NOT NULL,
  event_type VARCHAR(60) NOT NULL,
  message TEXT NOT NULL,
  recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_security_events_session (session_id),
  INDEX idx_security_events_type (event_type),
  CONSTRAINT fk_security_events_session
    FOREIGN KEY (session_id) REFERENCES exam_sessions(id)
    ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS system_checks (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  target VARCHAR(255) NOT NULL,
  status VARCHAR(40) NOT NULL,
  note TEXT NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

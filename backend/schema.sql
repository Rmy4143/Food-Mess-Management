-- ====================================================================
-- KUMKUM MESS MANAGEMENT SYSTEM - RELATIONAL MYSQL DATABASE SCHEMA
-- ====================================================================
-- Database Schema for Food/Mess Management System
-- Supports: Google Forms -> Google Sheets -> REST API -> MySQL -> Android
-- ====================================================================

CREATE DATABASE IF NOT EXISTS `kumkum_mess_db` 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE `kumkum_mess_db`;

-- --------------------------------------------------------------------
-- 1. ADMIN USERS TABLE
-- --------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `admin_users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `email` VARCHAR(191) NOT NULL UNIQUE,
    `owner_name` VARCHAR(150) NOT NULL,
    `mobile` VARCHAR(20) NOT NULL,
    `mess_name` VARCHAR(150) NOT NULL DEFAULT 'KumKum Mess',
    `mess_address` TEXT NOT NULL,
    `default_monthly_fee` DECIMAL(10, 2) NOT NULL DEFAULT 4500.00,
    `password_hash` VARCHAR(255) NOT NULL,
    `password_salt` VARCHAR(128) NOT NULL,
    `jwt_token` VARCHAR(512) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `last_login` TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_admin_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------------------
-- 2. REGISTRATIONS TABLE (Google Form Submissions & Approvals)
-- --------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `registrations` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_email` VARCHAR(191) NOT NULL,
    `google_form_submission_id` VARCHAR(191) NOT NULL UNIQUE,
    `name` VARCHAR(150) NOT NULL,
    `mobile` VARCHAR(20) NOT NULL,
    `address` TEXT NOT NULL,
    `college` VARCHAR(150) NOT NULL,
    `age` INT NOT NULL DEFAULT 19,
    `months` INT NOT NULL DEFAULT 1,
    `declared_amount` DECIMAL(10, 2) NOT NULL,
    `mess_tag` VARCHAR(50) NOT NULL DEFAULT 'KUMKUM',
    `status` ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    `submission_timestamp` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `verified_by` VARCHAR(191) NULL,
    `verification_date` TIMESTAMP NULL,
    `notes` TEXT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_reg_user_email` (`user_email`),
    INDEX `idx_reg_status` (`status`),
    INDEX `idx_reg_submission_id` (`google_form_submission_id`),
    CONSTRAINT `fk_registrations_admin` FOREIGN KEY (`user_email`) 
        REFERENCES `admin_users` (`email`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------------------
-- 3. STUDENTS TABLE (Approved/Active Enrolled Students)
-- --------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `students` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_email` VARCHAR(191) NOT NULL,
    `registration_id` BIGINT NULL,
    `google_form_submission_id` VARCHAR(191) NULL,
    `name` VARCHAR(150) NOT NULL,
    `mobile` VARCHAR(20) NOT NULL,
    `address` TEXT NOT NULL,
    `college` VARCHAR(150) NOT NULL,
    `age` INT NOT NULL DEFAULT 19,
    `months` INT NOT NULL DEFAULT 1,
    `monthly_amount` DECIMAL(10, 2) NOT NULL DEFAULT 4500.00,
    `total_fees` DECIMAL(10, 2) NOT NULL DEFAULT 4500.00,
    `amount_paid` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `remaining_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `mess_tag` VARCHAR(50) NOT NULL DEFAULT 'KUMKUM',
    `photo_path` TEXT NULL,
    `status` ENUM('Active', 'Inactive', 'Completed') NOT NULL DEFAULT 'Active',
    `enrollment_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_students_user_email` (`user_email`),
    INDEX `idx_students_status` (`status`),
    INDEX `idx_students_mobile` (`mobile`),
    CONSTRAINT `fk_students_admin` FOREIGN KEY (`user_email`) 
        REFERENCES `admin_users` (`email`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_students_registration` FOREIGN KEY (`registration_id`) 
        REFERENCES `registrations` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------------------
-- 4. PAYMENTS TABLE (Verified Payment Transactions & History)
-- --------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `payments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_email` VARCHAR(191) NOT NULL,
    `student_id` BIGINT NULL,
    `registration_id` BIGINT NULL,
    `student_name` VARCHAR(150) NOT NULL,
    `expected_amount` DECIMAL(10, 2) NOT NULL,
    `amount` DECIMAL(10, 2) NOT NULL,
    `months` INT NOT NULL DEFAULT 1,
    `payment_mode` VARCHAR(50) NOT NULL DEFAULT 'Manual Verification (UPI/Cash)',
    `payment_status` ENUM('VERIFIED', 'PENDING', 'REJECTED') NOT NULL DEFAULT 'VERIFIED',
    `verified_by` VARCHAR(191) NOT NULL,
    `verification_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `payment_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `month_year` VARCHAR(50) NOT NULL,
    `receipt_number` VARCHAR(100) NULL,
    `notes` TEXT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_payments_user_email` (`user_email`),
    INDEX `idx_payments_student_id` (`student_id`),
    INDEX `idx_payments_date` (`payment_date`),
    CONSTRAINT `fk_payments_admin` FOREIGN KEY (`user_email`) 
        REFERENCES `admin_users` (`email`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_payments_student` FOREIGN KEY (`student_id`) 
        REFERENCES `students` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------------------
-- 5. GOOGLE SHEET SYNC LOGS TABLE (Audit & Idempotency)
-- --------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `google_sheet_sync_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_email` VARCHAR(191) NOT NULL,
    `spreadsheet_id` VARCHAR(191) NOT NULL,
    `sheet_name` VARCHAR(100) NOT NULL DEFAULT 'Form Responses 1',
    `records_fetched` INT NOT NULL DEFAULT 0,
    `new_records_inserted` INT NOT NULL DEFAULT 0,
    `sync_status` VARCHAR(50) NOT NULL DEFAULT 'SUCCESS',
    `error_message` TEXT NULL,
    `synced_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_sync_user` (`user_email`),
    INDEX `idx_sync_time` (`synced_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------------------
-- SAMPLE SEED DATA
-- --------------------------------------------------------------------
INSERT INTO `admin_users` (`email`, `owner_name`, `mobile`, `mess_name`, `mess_address`, `default_monthly_fee`, `password_hash`, `password_salt`)
VALUES 
('admin@kumkummess.com', 'Bhagyesh Joshi', '+91 8459406802', 'KumKum Mess & Dining', 'Plot No. 42, Anand Nagar, Pune 411038', 4500.00, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 'sample_salt')
ON DUPLICATE KEY UPDATE `owner_name` = VALUES(`owner_name`);

INSERT INTO `registrations` (`user_email`, `google_form_submission_id`, `name`, `mobile`, `address`, `college`, `age`, `months`, `declared_amount`, `mess_tag`, `status`)
VALUES
('admin@kumkummess.com', 'GF-2026-0829-001', 'Rahul Patil', '+91 9823456711', 'Hostel B, Room 204', 'DBATU Lonere', 20, 2, 5000.00, 'KUMKUM', 'PENDING'),
('admin@kumkummess.com', 'GF-2026-0829-002', 'Amit More', '+91 9845123908', 'Shraddha PG, Near College Gate', 'COEP Technological University', 21, 1, 2500.00, 'KUMKUM', 'PENDING'),
('admin@kumkummess.com', 'GF-2026-0829-003', 'Pooja Deshmukh', '+91 9765432190', 'Girls Hostel Block C', 'MIT World Peace University', 19, 3, 7500.00, 'KUMKUM', 'PENDING')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

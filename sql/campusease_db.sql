-- ============================================================================
-- CampusEase - Database Creation & Setup Script for XAMPP MySQL / MariaDB
-- Project: CampusEase – Simplified Campus Workflow Management System
-- File: sql/campusease_db.sql
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `campusease_db` 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE `campusease_db`;

-- ----------------------------------------------------------------------------
-- 1. Table: users
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `notifications`;
DROP TABLE IF EXISTS `asset_maintenance_history`;
DROP TABLE IF EXISTS `facility_bookings`;
DROP TABLE IF EXISTS `approval_workflow_logs`;
DROP TABLE IF EXISTS `campus_requests`;
DROP TABLE IF EXISTS `facilities`;
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(50) NOT NULL,
  `department` VARCHAR(255) DEFAULT NULL,
  `phone_number` VARCHAR(255) DEFAULT NULL,
  `created_date` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Table: facilities
-- ----------------------------------------------------------------------------
CREATE TABLE `facilities` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `category` VARCHAR(50) NOT NULL,
  `capacity` INT DEFAULT NULL,
  `location` VARCHAR(255) DEFAULT NULL,
  `features` VARCHAR(255) DEFAULT NULL,
  `is_available` TINYINT(1) DEFAULT 1,
  `image_url` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Table: campus_requests
-- ----------------------------------------------------------------------------
CREATE TABLE `campus_requests` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_number` VARCHAR(255) NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `description` TEXT DEFAULT NULL,
  `request_type` VARCHAR(50) NOT NULL,
  `priority` VARCHAR(50) NOT NULL,
  `status` VARCHAR(50) NOT NULL,
  `requester_id` BIGINT NOT NULL,
  `assigned_staff_id` BIGINT DEFAULT NULL,
  `deadline` DATETIME(6) DEFAULT NULL,
  `resolution_notes` TEXT DEFAULT NULL,
  `location` VARCHAR(255) DEFAULT NULL,
  `asset_category` VARCHAR(255) DEFAULT NULL,
  `photo_path` VARCHAR(255) DEFAULT NULL,
  `estimated_cost` DOUBLE DEFAULT NULL,
  `actual_cost` DOUBLE DEFAULT NULL,
  `created_date` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  `updated_date` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_requests_request_number` (`request_number`),
  KEY `idx_requests_requester` (`requester_id`),
  KEY `idx_requests_assigned_staff` (`assigned_staff_id`),
  CONSTRAINT `fk_requests_requester` FOREIGN KEY (`requester_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_requests_assigned_staff` FOREIGN KEY (`assigned_staff_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Table: approval_workflow_logs
-- ----------------------------------------------------------------------------
CREATE TABLE `approval_workflow_logs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `action_by_id` BIGINT NOT NULL,
  `action_role` VARCHAR(50) DEFAULT NULL,
  `previous_status` VARCHAR(50) DEFAULT NULL,
  `new_status` VARCHAR(50) DEFAULT NULL,
  `comments` VARCHAR(1000) DEFAULT NULL,
  `digital_signature_stamp` VARCHAR(255) DEFAULT NULL,
  `timestamp` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `idx_logs_request` (`request_id`),
  KEY `idx_logs_action_by` (`action_by_id`),
  CONSTRAINT `fk_logs_request` FOREIGN KEY (`request_id`) REFERENCES `campus_requests` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_logs_action_by` FOREIGN KEY (`action_by_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Table: facility_bookings
-- ----------------------------------------------------------------------------
CREATE TABLE `facility_bookings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `facility_id` BIGINT NOT NULL,
  `request_id` BIGINT DEFAULT NULL,
  `booked_by_id` BIGINT NOT NULL,
  `start_time` DATETIME(6) NOT NULL,
  `end_time` DATETIME(6) NOT NULL,
  `purpose` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bookings_facility` (`facility_id`),
  KEY `idx_bookings_request` (`request_id`),
  KEY `idx_bookings_booked_by` (`booked_by_id`),
  CONSTRAINT `fk_bookings_facility` FOREIGN KEY (`facility_id`) REFERENCES `facilities` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bookings_request` FOREIGN KEY (`request_id`) REFERENCES `campus_requests` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_bookings_booked_by` FOREIGN KEY (`booked_by_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Table: asset_maintenance_history
-- ----------------------------------------------------------------------------
CREATE TABLE `asset_maintenance_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `asset_name` VARCHAR(255) NOT NULL,
  `location` VARCHAR(255) NOT NULL,
  `issue_type` VARCHAR(255) DEFAULT NULL,
  `repaired_by_id` BIGINT DEFAULT NULL,
  `repair_cost` DOUBLE DEFAULT NULL,
  `repair_date` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  `resolution_summary` VARCHAR(1500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_repaired_by` (`repaired_by_id`),
  CONSTRAINT `fk_asset_repaired_by` FOREIGN KEY (`repaired_by_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Table: notifications
-- ----------------------------------------------------------------------------
CREATE TABLE `notifications` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `recipient_id` BIGINT NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `message` VARCHAR(1000) NOT NULL,
  `link_url` VARCHAR(255) DEFAULT NULL,
  `is_read` TINYINT(1) DEFAULT 0,
  `created_date` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `idx_notifications_recipient` (`recipient_id`),
  CONSTRAINT `fk_notifications_recipient` FOREIGN KEY (`recipient_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================================
-- SEED DATA INSERTION
-- Password for all default accounts is: password123
-- BCrypt Hash: $2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a
-- ============================================================================

-- Seed Users
INSERT INTO `users` (`id`, `name`, `email`, `password`, `role`, `department`, `phone_number`, `created_date`) VALUES
(1, 'System Admin', 'admin@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_ADMIN', 'IT Infrastructure', '+1-555-0100', NOW()),
(2, 'Dr. Robert Vance (Principal)', 'principal@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_PRINCIPAL', 'Executive Management', '+1-555-0101', NOW()),
(3, 'Prof. Alan Turing (HOD)', 'hod.cs@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_HOD', 'Computer Science', '+1-555-0102', NOW()),
(4, 'Dr. Grace Hopper', 'faculty.john@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_FACULTY', 'Computer Science', '+1-555-0103', NOW()),
(5, 'Alex Mercer', 'student.alex@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_STUDENT', 'Computer Science', '+1-555-0104', NOW()),
(6, 'David Miller (Supervisor)', 'supervisor.david@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_SUPERVISOR', 'Estate & Facilities', '+1-555-0105', NOW()),
(7, 'Bob Taylor (Maintenance)', 'maint.bob@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_MAINTENANCE_STAFF', 'Maintenance Department', '+1-555-0106', NOW()),
(8, 'Sarah Jenkins (IT)', 'it.sarah@campusease.edu', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_IT_STAFF', 'IT Helpdesk', '+1-555-0107', NOW());

-- Seed Facilities
INSERT INTO `facilities` (`id`, `name`, `category`, `capacity`, `location`, `features`, `is_available`, `image_url`) VALUES
(1, 'Grand Central Auditorium', 'AUDITORIUM', 500, 'Block A, Ground Floor', 'Surround Sound, Dual 4K Projectors, Stage Lighting, AC', 1, 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=600'),
(2, 'Seminar Hall Alpha', 'SEMINAR_HALL', 150, 'Block B, 2nd Floor', 'HD Projector, Wireless Mics, Tiered Seating, Air Conditioned', 1, 'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=600'),
(3, 'Advanced Computing Lab 302', 'LAB', 60, 'Block C, 3rd Floor', '60 High-spec Workstations, Gigabit Ethernet, Smart Board', 1, 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=600'),
(4, 'Interactive Classroom 101', 'CLASSROOM', 80, 'Block A, 1st Floor', 'Smart TV, Ergonomic Furniture, High Speed Wi-Fi', 1, 'https://images.unsplash.com/photo-1580582932707-520aed937b7b?w=600'),
(5, 'Executive Boardroom', 'CONFERENCE_ROOM', 30, 'Admin Block, 4th Floor', 'Video Conferencing System, Glassboard, Leather Chairs', 1, 'https://images.unsplash.com/photo-1431540015161-0bf868a2d407?w=600');

-- Seed Campus Requests
INSERT INTO `campus_requests` (`id`, `request_number`, `title`, `description`, `request_type`, `priority`, `status`, `requester_id`, `assigned_staff_id`, `deadline`, `resolution_notes`, `location`, `asset_category`, `estimated_cost`, `actual_cost`, `created_date`, `updated_date`) VALUES
(1, 'REQ-2026-1001', 'Annual International AI & Tech Symposium 2026', 'A 2-day flagship tech conference featuring guest speakers from industry leaders, workshops, and hackathons.', 'EVENT', 'HIGH', 'PENDING_PRINCIPAL', 5, NULL, DATE_ADD(NOW(), INTERVAL 14 DAY), NULL, 'Grand Central Auditorium', NULL, 1200.00, NULL, NOW(), NOW()),
(2, 'REQ-2026-1002', 'Broken Air Conditioner & Cooling Leak in Lab 302', 'AC unit is making loud noise and leaking water near workstation #14.', 'MAINTENANCE', 'URGENT', 'COMPLETED', 5, 7, DATE_ADD(NOW(), INTERVAL 1 DAY), 'Replaced damaged compressor coil and refilled refrigerant.', 'Block C, Room 302', 'AC', NULL, 245.50, NOW(), NOW()),
(3, 'REQ-2026-1003', 'Wi-Fi Access Point Offline in Seminar Hall Alpha', 'Students unable to connect to Campus-Secure SSID during guest lecture.', 'IT_SUPPORT', 'HIGH', 'IN_PROGRESS', 4, 8, DATE_ADD(NOW(), INTERVAL 2 DAY), NULL, 'Block B, Seminar Hall Alpha', 'Wi-Fi', NULL, NULL, NOW(), NOW());

-- Seed Approval Workflow Logs
INSERT INTO `approval_workflow_logs` (`id`, `request_id`, `action_by_id`, `action_role`, `previous_status`, `new_status`, `comments`, `digital_signature_stamp`, `timestamp`) VALUES
(1, 1, 4, 'ROLE_FACULTY', 'PENDING_FACULTY', 'PENDING_HOD', 'Excellent proposal. Event aligns with departmental goals.', 'SIG-FACULTY-4-2026', NOW()),
(2, 1, 3, 'ROLE_HOD', 'PENDING_HOD', 'PENDING_PRINCIPAL', 'Budget allocated from department fund. Approved.', 'SIG-HOD-3-2026', NOW()),
(3, 2, 6, 'ROLE_SUPERVISOR', 'PENDING_ASSIGNMENT', 'IN_PROGRESS', 'Assigned to Bob Taylor for immediate inspection.', 'SIG-SUPERVISOR-6-2026', NOW()),
(4, 2, 7, 'ROLE_MAINTENANCE_STAFF', 'IN_PROGRESS', 'COMPLETED', 'Replaced damaged compressor coil and refilled refrigerant.', 'SIG-MAINTENANCE-7-2026', NOW()),
(5, 3, 8, 'ROLE_IT_STAFF', 'PENDING_ASSIGNMENT', 'IN_PROGRESS', 'Assigned to Sarah Jenkins.', 'SIG-IT-8-2026', NOW());

-- Seed Facility Bookings
INSERT INTO `facility_bookings` (`id`, `facility_id`, `request_id`, `booked_by_id`, `start_time`, `end_time`, `purpose`, `status`) VALUES
(1, 2, NULL, 4, DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY) + INTERVAL 10 HOUR, DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY) + INTERVAL 13 HOUR, 'Department Research Seminar', 'APPROVED');

-- Seed Asset Maintenance History
INSERT INTO `asset_maintenance_history` (`id`, `asset_name`, `location`, `issue_type`, `repaired_by_id`, `repair_cost`, `repair_date`, `resolution_summary`) VALUES
(1, 'AC Unit - Lab 302', 'Block C, Room 302', 'Compressor Failure & Leak', 7, 245.50, NOW(), 'Replaced damaged compressor coil and refilled refrigerant.');

-- Seed Notifications
INSERT INTO `notifications` (`id`, `recipient_id`, `title`, `message`, `link_url`, `is_read`, `created_date`) VALUES
(1, 5, 'Request Updated', 'Your request REQ-2026-1001 for Annual International AI & Tech Symposium 2026 has been approved by HOD and is now pending Principal approval.', '/requests/1', 0, NOW()),
(2, 7, 'New Work Order Assigned', 'You have been assigned to maintenance request REQ-2026-1002: Broken Air Conditioner & Cooling Leak in Lab 302.', '/requests/2', 1, NOW());

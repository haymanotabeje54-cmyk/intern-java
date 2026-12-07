
-- =====================================================
-- STUDENT INTERNSHIP MANAGEMENT SYSTEM
-- Database Schema
-- MySQL Server 26.10.0
-- =====================================================

CREATE DATABASE IF NOT EXISTS internship_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE internship_management;

-- =====================================================
-- 1. DEPARTMENTS
-- =====================================================

CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- =====================================================
-- 2. USERS
-- =====================================================

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150),
    email VARCHAR(150),
    password_hash VARCHAR(255),
    role VARCHAR(50),
    UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB;

-- =====================================================
-- 3. COMPANIES
-- =====================================================

CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    contact VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- =====================================================
-- 4. STUDENTS
-- =====================================================

CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    student_number VARCHAR(50) NOT NULL,
    department_id BIGINT,
    phone_number VARCHAR(30),
    academic_status VARCHAR(30),

    UNIQUE KEY uq_students_number (student_number),

    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_students_department
        FOREIGN KEY (department_id) REFERENCES departments(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 5. MENTORS
-- =====================================================

CREATE TABLE IF NOT EXISTS mentors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,

    CONSTRAINT fk_mentors_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 6. COMPANY SUPERVISORS
-- =====================================================

CREATE TABLE IF NOT EXISTS company_supervisors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    company_id BIGINT,

    CONSTRAINT fk_supervisors_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_supervisors_company
        FOREIGN KEY (company_id) REFERENCES companies(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 7. APPLICATIONS
-- =====================================================

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    company_id BIGINT,
    status VARCHAR(50) NOT NULL,
    application_date DATE NOT NULL,

    CONSTRAINT fk_applications_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_applications_company
        FOREIGN KEY (company_id) REFERENCES companies(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 8. PLACEMENTS
-- =====================================================

CREATE TABLE IF NOT EXISTS placements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    company_id BIGINT,
    assignment_date DATE,

    CONSTRAINT fk_placements_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_placements_company
        FOREIGN KEY (company_id) REFERENCES companies(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 9. WORK PLANS
-- =====================================================

CREATE TABLE IF NOT EXISTS work_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    mentor_id BIGINT,
    week INT,
    file_path VARCHAR(500),
    status VARCHAR(50),

    CONSTRAINT fk_workplans_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_workplans_mentor
        FOREIGN KEY (mentor_id) REFERENCES mentors(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 10. ATTENDANCE
-- =====================================================

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    supervisor_id BIGINT,
    attendance_date DATE,
    status VARCHAR(30),

    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_attendance_supervisor
        FOREIGN KEY (supervisor_id) REFERENCES company_supervisors(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 11. FEEDBACK
-- =====================================================

CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT,
    mentor_id BIGINT,
    comments TEXT,

    CONSTRAINT fk_feedback_workplan
        FOREIGN KEY (plan_id) REFERENCES work_plans(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_feedback_mentor
        FOREIGN KEY (mentor_id) REFERENCES mentors(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 12. RESULTS
-- =====================================================

CREATE TABLE IF NOT EXISTS results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    result_details TEXT,
    submission_date DATE,

    CONSTRAINT fk_results_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 13. PAYMENTS
-- =====================================================

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    amount DECIMAL(12,2),
    payment_date DATE,
    status VARCHAR(30),
    reference VARCHAR(100),

    UNIQUE KEY uq_payments_reference (reference),

    CONSTRAINT fk_payments_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 14. NOTIFICATIONS
-- =====================================================

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    message TEXT,
    notification_date DATETIME,
    status VARCHAR(30),

    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 15. COMPANY EVALUATIONS
-- =====================================================

CREATE TABLE IF NOT EXISTS company_evaluations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    supervisor_id BIGINT,
    evaluation_date DATE,
    scores TEXT,
    feedback TEXT,

    CONSTRAINT fk_evaluations_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE SET NULL ON UPDATE CASCADE,

    CONSTRAINT fk_evaluations_supervisor
        FOREIGN KEY (supervisor_id) REFERENCES company_supervisors(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- END OF DATABASE SCHEMA
-- =====================================================

-- Student Academic Management System database
-- Safe to run in phpMyAdmin. Does not modify the old studata database.
CREATE DATABASE IF NOT EXISTS student_academic_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_academic_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(80) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role ENUM('ADMIN','STUDENT') NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  registration_no VARCHAR(40) NOT NULL UNIQUE,
  user_id BIGINT NULL UNIQUE,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(80) NOT NULL,
  father_name VARCHAR(160),
  date_of_birth DATE,
  gender VARCHAR(20),
  phone VARCHAR(30),
  email VARCHAR(160),
  address TEXT,
  emergency_contact VARCHAR(40),
  program VARCHAR(120) NOT NULL DEFAULT 'BS Software Engineering',
  batch ENUM('Fall 2024','Fall 2023','Fall 2022','Fall 2021') NOT NULL,
  admission_date DATE,
  current_semester TINYINT NOT NULL DEFAULT 1,
  enrollment_status ENUM('ACTIVE','INACTIVE','GRADUATED','SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
  CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS semesters (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  semester_number TINYINT NOT NULL UNIQUE,
  semester_name VARCHAR(40) NOT NULL
) ENGINE=InnoDB;

INSERT IGNORE INTO semesters (semester_number, semester_name) VALUES
(1,'Semester 1'),(2,'Semester 2'),(3,'Semester 3'),(4,'Semester 4'),
(5,'Semester 5'),(6,'Semester 6'),(7,'Semester 7'),(8,'Semester 8');

CREATE TABLE IF NOT EXISTS courses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_code VARCHAR(30) NOT NULL UNIQUE,
  course_title VARCHAR(180) NOT NULL,
  semester_id BIGINT NOT NULL,
  prerequisite_course_id BIGINT NULL,
  theory_credit_hours TINYINT NOT NULL DEFAULT 0,
  lab_credit_hours TINYINT NOT NULL DEFAULT 0,
  total_credit_hours TINYINT AS (theory_credit_hours + lab_credit_hours) STORED,
  course_type ENUM('CORE','ELECTIVE','UNIVERSITY','GENERAL') NOT NULL DEFAULT 'CORE',
  active BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (semester_id) REFERENCES semesters(id),
  FOREIGN KEY (prerequisite_course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_courses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  academic_year VARCHAR(20) NOT NULL,
  enrollment_status ENUM('ENROLLED','COMPLETED','WITHDRAWN','FAILED') NOT NULL DEFAULT 'ENROLLED',
  UNIQUE KEY uq_student_course_year (student_id, course_id, academic_year),
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_course_id BIGINT NOT NULL,
  class_date DATE NOT NULL,
  status ENUM('PRESENT','ABSENT','LATE','EXCUSED') NOT NULL,
  UNIQUE KEY uq_attendance_day (student_course_id, class_date),
  FOREIGN KEY (student_course_id) REFERENCES student_courses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS assessments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  assessment_name VARCHAR(120) NOT NULL,
  assessment_type ENUM('QUIZ','ASSIGNMENT','MIDTERM','FINAL','PROJECT','LAB','OTHER') NOT NULL,
  total_marks DECIMAL(7,2) NOT NULL,
  weight_percentage DECIMAL(5,2) NOT NULL,
  assessment_date DATE,
  FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS assessment_marks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  assessment_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  obtained_marks DECIMAL(7,2) NOT NULL DEFAULT 0,
  entered_by BIGINT NULL,
  UNIQUE KEY uq_assessment_student (assessment_id, student_id),
  FOREIGN KEY (assessment_id) REFERENCES assessments(id) ON DELETE CASCADE,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (entered_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS grading_scale (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  letter_grade VARCHAR(3) NOT NULL UNIQUE,
  min_percentage DECIMAL(5,2) NOT NULL,
  max_percentage DECIMAL(5,2) NOT NULL,
  grade_point DECIMAL(3,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS course_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_course_id BIGINT NOT NULL UNIQUE,
  total_percentage DECIMAL(5,2),
  grade_id BIGINT NULL,
  grade_points DECIMAL(3,2),
  quality_points DECIMAL(7,3),
  result_status ENUM('PENDING','PASS','FAIL') NOT NULL DEFAULT 'PENDING',
  FOREIGN KEY (student_course_id) REFERENCES student_courses(id) ON DELETE CASCADE,
  FOREIGN KEY (grade_id) REFERENCES grading_scale(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS semester_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  semester_id BIGINT NOT NULL,
  sgpa DECIMAL(4,2),
  cgpa DECIMAL(4,2),
  semester_credits DECIMAL(5,2) NOT NULL DEFAULT 0,
  cumulative_credits DECIMAL(6,2) NOT NULL DEFAULT 0,
  UNIQUE KEY uq_student_semester (student_id, semester_id),
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (semester_id) REFERENCES semesters(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fee_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  semester_id BIGINT NOT NULL,
  fee_type VARCHAR(80) NOT NULL,
  amount_due DECIMAL(10,2) NOT NULL,
  amount_paid DECIMAL(10,2) NOT NULL DEFAULT 0,
  due_date DATE,
  payment_date DATE,
  payment_method VARCHAR(40),
  receipt_number VARCHAR(80),
  status ENUM('UNPAID','PARTIAL','PAID','OVERDUE') NOT NULL DEFAULT 'UNPAID',
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (semester_id) REFERENCES semesters(id)
) ENGINE=InnoDB;

CREATE INDEX idx_students_batch ON students(batch);
CREATE INDEX idx_student_courses_student ON student_courses(student_id);
CREATE INDEX idx_attendance_date ON attendance(class_date);
CREATE INDEX idx_assessments_course ON assessments(course_id);
CREATE INDEX idx_fees_student ON fee_records(student_id);

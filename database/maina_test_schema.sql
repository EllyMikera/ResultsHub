-- LOCAL TEST SCHEMA (Maina-owned module smoke test only)
-- DO NOT treat as final team schema. database/schema.sql is the team source of truth (currently placeholder).
-- TO CONFIRM WITH DB TEAM: table/column names, types, constraints, and UUID storage conventions.

CREATE DATABASE IF NOT EXISTS resultshub_maina_test;
USE resultshub_maina_test;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS Complaint;
DROP TABLE IF EXISTS TeachingAssignment;
DROP TABLE IF EXISTS StudentRegistration;
DROP TABLE IF EXISTS UserAccount;
DROP TABLE IF EXISTS CourseUnit;
DROP TABLE IF EXISTS Staff;
DROP TABLE IF EXISTS Department;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE Department (
  DeptId BINARY(16) NOT NULL,
  name VARCHAR(100) NOT NULL,
  hod BINARY(16) NULL,
  PRIMARY KEY (DeptId)
);

CREATE TABLE Staff (
  staffId BINARY(16) NOT NULL,
  staffNumber VARCHAR(50) NOT NULL,
  name VARCHAR(100) NOT NULL,
  `rank` VARCHAR(50) NOT NULL,
  dateofBirth DATE NOT NULL,
  gender VARCHAR(20) NOT NULL,
  deptId BINARY(16) NULL,
  PRIMARY KEY (staffId),
  UNIQUE KEY uq_staff_number (staffNumber),
  CONSTRAINT fk_staff_dept FOREIGN KEY (deptId) REFERENCES Department(DeptId)
);

ALTER TABLE Department
  ADD CONSTRAINT fk_department_hod FOREIGN KEY (hod) REFERENCES Staff(staffId);

CREATE TABLE CourseUnit (
  code BINARY(16) NOT NULL,
  name VARCHAR(100) NOT NULL,
  PRIMARY KEY (code)
);

CREATE TABLE StudentRegistration (
  registrationId BINARY(16) NOT NULL,
  studentNo BINARY(16) NOT NULL,
  courseCode BINARY(16) NOT NULL,
  academicYear VARCHAR(20) NOT NULL,
  semester INT NOT NULL,
  PRIMARY KEY (registrationId),
  CONSTRAINT fk_reg_course FOREIGN KEY (courseCode) REFERENCES CourseUnit(code)
);

CREATE TABLE TeachingAssignment (
  assignmentId BINARY(16) NOT NULL,
  staffId BINARY(16) NOT NULL,
  courseCode BINARY(16) NOT NULL,
  academicYear VARCHAR(20) NOT NULL,
  semester INT NOT NULL,
  PRIMARY KEY (assignmentId),
  UNIQUE KEY uq_teaching_assignment (staffId, courseCode, academicYear, semester),
  CONSTRAINT fk_ta_staff FOREIGN KEY (staffId) REFERENCES Staff(staffId),
  CONSTRAINT fk_ta_course FOREIGN KEY (courseCode) REFERENCES CourseUnit(code)
);

CREATE TABLE Complaint (
  complaintId BINARY(16) NOT NULL,
  registrationId BINARY(16) NOT NULL,
  complaintDescription TEXT NOT NULL,
  response TEXT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  dateSubmitted DATETIME NOT NULL,
  PRIMARY KEY (complaintId),
  CONSTRAINT fk_complaint_registration FOREIGN KEY (registrationId) REFERENCES StudentRegistration(registrationId)
);

CREATE TABLE UserAccount (
  userId BINARY(16) NOT NULL,
  username VARCHAR(100) NOT NULL,
  passwordHash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  staffId BINARY(16) NULL,
  studentNo BINARY(16) NULL,
  mustChangePassword BOOLEAN NOT NULL DEFAULT TRUE,
  isActive BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (userId),
  UNIQUE KEY uq_user_username (username),
  CONSTRAINT fk_user_staff FOREIGN KEY (staffId) REFERENCES Staff(staffId)
);

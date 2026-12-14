SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS SeatAllocation, RoomAllocation, Complaint, Results,
  StudentRegistration, TeachingAssignment, UserAccount, Room, CourseUnit,
  Student, Staff, Department;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE Department (
  DeptId BINARY(16) PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  hod BINARY(16) NULL
);

CREATE TABLE Staff (
  staffId BINARY(16) PRIMARY KEY,
  staffNumber VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  `rank` VARCHAR(50) NOT NULL,
  dateofBirth DATE NOT NULL,
  gender CHAR(1) NOT NULL,
  deptId BINARY(16) NOT NULL,
  FOREIGN KEY (deptId) REFERENCES Department (DeptId)
);

-- It adds a foreign key to the Department table that was already created. 
-- The key says that every value in Department.hod must match an existing staffId in Staff, or be NULL. So a department's head can only be a real staff member.
ALTER TABLE Department
  ADD FOREIGN KEY (hod) REFERENCES Staff (staffId);

CREATE TABLE Student (
  studentNo BINARY(16) PRIMARY KEY,
  registrationNo VARCHAR(30) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  dateOfBirth DATE NOT NULL,
  gender CHAR(1) NOT NULL,
  nationality VARCHAR(50) NOT NULL
);

CREATE TABLE CourseUnit (
  code BINARY(16) PRIMARY KEY,
  unitCode VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(150) NOT NULL,
  creditUnits INT NOT NULL,
  homeDept BINARY(16) NOT NULL,
  FOREIGN KEY (homeDept) REFERENCES Department (DeptId)
);

CREATE TABLE Room (
  roomId BINARY(16) PRIMARY KEY,
  roomName VARCHAR(50) NOT NULL UNIQUE,
  capacity INT NOT NULL
);

CREATE TABLE UserAccount (
  userId BINARY(16) PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  passwordHash VARCHAR(100) NOT NULL,
  role VARCHAR(10) NOT NULL,
  staffId BINARY(16) NULL UNIQUE,
  studentNo BINARY(16) NULL UNIQUE,
  mustChangePassword BOOLEAN NOT NULL DEFAULT TRUE,
  isActive BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (staffId) REFERENCES Staff (staffId),
  FOREIGN KEY (studentNo) REFERENCES Student (studentNo)
);

CREATE TABLE TeachingAssignment (
  assignmentId BINARY(16) PRIMARY KEY,
  staffId BINARY(16) NOT NULL,
  courseCode BINARY(16) NOT NULL,
  academicYear VARCHAR(9) NOT NULL,
  semester INT NOT NULL,
  UNIQUE (staffId, courseCode, academicYear, semester),
  FOREIGN KEY (staffId) REFERENCES Staff (staffId),
  FOREIGN KEY (courseCode) REFERENCES CourseUnit (code)
);

CREATE TABLE StudentRegistration (
  registrationId BINARY(16) PRIMARY KEY,
  studentNo BINARY(16) NOT NULL,
  courseCode BINARY(16) NOT NULL,
  academicYear VARCHAR(9) NOT NULL,
  semester INT NOT NULL,
  UNIQUE (studentNo, courseCode, academicYear, semester),
  FOREIGN KEY (studentNo) REFERENCES Student (studentNo),
  FOREIGN KEY (courseCode) REFERENCES CourseUnit (code)
);

CREATE TABLE Results (
  resultId BINARY(16) PRIMARY KEY,
  registrationId BINARY(16) NOT NULL UNIQUE,
  courseWork DECIMAL(5,2) NULL,
  exam DECIMAL(5,2) NULL,
  FOREIGN KEY (registrationId) REFERENCES StudentRegistration (registrationId)
);

CREATE TABLE Complaint (
  complaintId BINARY(16) PRIMARY KEY,
  registrationId BINARY(16) NOT NULL,
  complaintDescription TEXT NOT NULL,
  response TEXT NULL,
  status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
  dateSubmitted DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (registrationId) REFERENCES StudentRegistration (registrationId)
);

CREATE TABLE RoomAllocation (
  allocationId BINARY(16) PRIMARY KEY,
  roomId BINARY(16) NOT NULL,
  courseUnit BINARY(16) NOT NULL,
  `date` DATE NOT NULL,
  startTime TIME NOT NULL,
  endTime TIME NOT NULL,
  assessmentType VARCHAR(10) NOT NULL,
  FOREIGN KEY (roomId) REFERENCES Room (roomId),
  FOREIGN KEY (courseUnit) REFERENCES CourseUnit (code)
);

CREATE TABLE SeatAllocation (
  seatAllocationId BINARY(16) PRIMARY KEY,
  studentNo BINARY(16) NOT NULL,
  allocationId BINARY(16) NOT NULL,
  seatNumber INT NOT NULL,
  UNIQUE (allocationId, seatNumber),
  UNIQUE (allocationId, studentNo),
  FOREIGN KEY (studentNo) REFERENCES Student (studentNo),
  FOREIGN KEY (allocationId) REFERENCES RoomAllocation (allocationId)
);

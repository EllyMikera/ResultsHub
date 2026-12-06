-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: university
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `courseunit`
--

LOCK TABLES `courseunit` WRITE;
/*!40000 ALTER TABLE `courseunit` DISABLE KEYS */;
INSERT INTO `courseunit` VALUES ('CHEM204','Organic Chemistry','A','Applied Sciences','Mathematics and Applied Chemistry'),('COMP100','Computer Networks','A','Computing Sciences','Computer Science'),('COMP112','Object Oriented Programming','B','Computing Sciences','Computer Science'),('COMP200','Data Structures & Algorithms','A','Computing Sciences','Computer Science'),('MATH412','Estimation Theory','C','Applied Sciences','Mathematics and Applied Chemistry'),('SOEN300','Programming in Python','A','Engineering','Software Engineering'),('SOEN420','Special topics in Software Enginnering','A','Engineering','Software Engineering'),('STAT115','Complex Analysis','C','Applied Sciences','Mathematics and Applied Chemistry');
/*!40000 ALTER TABLE `courseunit` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `department`
--

LOCK TABLES `department` WRITE;
/*!40000 ALTER TABLE `department` DISABLE KEYS */;
INSERT INTO `department` VALUES ('D001','Computing Sciences','S002','H.O.D'),('D002','Engineering','S006','Admin'),('D003','Applied Sciences','S001','Dean');
/*!40000 ALTER TABLE `department` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `results`
--

LOCK TABLES `results` WRITE;
/*!40000 ALTER TABLE `results` DISABLE KEYS */;
INSERT INTO `results` VALUES (' CS20/0018/23','Computer Science','Computing Sciences','A','COMP100'),(' CS20/0018/23','Computer Science','Computing Sciences','B','COMP112'),(' CS20/0018/23','Computer Science','Computing Sciences','B','COMP200'),(' INP10/0010/24','Applied Statistics','Applied Sciences','A','STAT115'),('  INP15/0010/22','Mathematics & Applied Chemistry','Applied Sciences','A','MATH412'),('  INP15/0020/22','Mathematics & Applied Chemistry','Applied Sciences','B','MATH412'),('  INP15/0010/22','Mathematics & Applied Chemistry','Applied Sciences','A','CHEM204'),('  INP15/0020/22','Mathematics & Applied Chemistry','Applied Sciences','C','CHEM204'),('  INP15/0010/22','Mathematics & Applied Chemistry','Applied Sciences','C','STAT115'),('  INP15/0020/22','Mathematics & Applied Chemistry','Applied Sciences','B','STAT115'),(' SE13/0010/24','Software Engineering','Engineering','B','SOEN300'),(' SE13/0010/24','Software Engineering','Engineering','B','SOEN420');
/*!40000 ALTER TABLE `results` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `room`
--

LOCK TABLES `room` WRITE;
/*!40000 ALTER TABLE `room` DISABLE KEYS */;
INSERT INTO `room` VALUES ('R001','CompLab8',150),('R002','Hall15',50),('R003','MainCompLab',100),('R004','CompLab9',100),('R005','Hall16',150),('R006','Lab2',50),('R007','Lab1',100),('R008','Lab3',100);
/*!40000 ALTER TABLE `room` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `roomallocation`
--

LOCK TABLES `roomallocation` WRITE;
/*!40000 ALTER TABLE `roomallocation` DISABLE KEYS */;
INSERT INTO `roomallocation` VALUES ('R001','COMP200','2022-12-23','07:00:00','09:30:25','Dr.Martin Blake'),('R002','COMP100','2022-01-03','15:45:30','17:00:00','Dr.Nate Winchester'),('R003','COMP112','2022-01-01','10:00:45','12:05:00','Dr.Ann Moore'),('R004','STAT115','2023-12-14','09:00:00','11:30:00','Dr.Quinn Anderson'),('R005','SOEN300','2023-12-18','13:30:00','15:45:00','Dr.Grant Mercer'),('R006','SOEN420','2023-12-12','09:30:00','12:30:00','Dr.Olivia Bennet'),('R007','MATH412','2023-12-16','09:00:00','11:30:00','Dr.Ann Moore'),('R008','CHEM204','2023-12-20','13:00:00','15:30:00','Dr.Harper Reed');
/*!40000 ALTER TABLE `roomallocation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `staff`
--

LOCK TABLES `staff` WRITE;
/*!40000 ALTER TABLE `staff` DISABLE KEYS */;
INSERT INTO `staff` VALUES ('S001','Dr.Marvin Parker','Dean','1990-05-10','Male','D003'),('S002','Dr.Grant Mercer','H.O.D','1992-01-02','Male','D001'),('S006','Dr.Olivia Bennet','Admin','1988-10-20','Female','D002'),('S008','Dr.Nate Winchester','C.O.D','1984-08-03','Male','D003'),('S010','Dr.Ann Moore','Lecturer','1987-08-15','Female','D001'),('S011','Dr.Avery Campbell','Lecturer','1989-04-12','Female','D002'),('S012','Dr.Quinn Anderson','Lecturer','1991-07-23','Male','D003'),('S013','Dr.Harper Reed','Lecturer','1986-11-16','Female','D001');
/*!40000 ALTER TABLE `staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `student`
--

LOCK TABLES `student` WRITE;
/*!40000 ALTER TABLE `student` DISABLE KEYS */;
INSERT INTO `student` VALUES ('CS20/0018/23','Mwanakombo Jiwe','2000-06-17','Tanzanian','Female','Computer Science','SEAT009'),('INP10/0010/24','Asher Georges','2002-09-18','American','Female','Applied Statistics','SEAT015'),('INP15/0010/22','Jey Becky','2006-08-08','Kenyan','Female','Mathematics and Applied Chemistry','SEAT002'),('INP15/0020/22','Mkonzo Shirlean','2006-08-03','Nigerian','Female','Mathematics and Applied Chemistry','SEAT001'),('SE13/0010/24','Noah Feanely','2006-07-27','American','Male','Software Engineering','SEAT010');
/*!40000 ALTER TABLE `student` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-01 18:46:23

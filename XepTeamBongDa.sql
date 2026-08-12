USE master;
GO
IF EXISTS (SELECT * FROM sys.databases WHERE name = 'ThiTracNghiemDB')
BEGIN
    ALTER DATABASE ThiTracNghiemDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE ThiTracNghiemDB;
END
GO
CREATE DATABASE ThiTracNghiemDB;
GO
USE ThiTracNghiemDB;
GO

-- 1. Bảng Người dùng
CREATE TABLE Users (
    Username VARCHAR(50) PRIMARY KEY,
    Password VARCHAR(50) NOT NULL,
    FullName NVARCHAR(100) NOT NULL,
    Role VARCHAR(20) NOT NULL, -- 'Student' hoặc 'Teacher'
    Status BIT NOT NULL        -- 1: Hoạt động, 0: Khóa
);

-- 2. Bảng Môn học
CREATE TABLE Subjects (
    SubjectID INT IDENTITY(1,1) PRIMARY KEY,
    SubjectName NVARCHAR(100) NOT NULL
);

-- 3. Bảng Đề thi
CREATE TABLE Exams (
    ExamID INT IDENTITY(1,1) PRIMARY KEY,
    SubjectID INT FOREIGN KEY REFERENCES Subjects(SubjectID),
    ExamName NVARCHAR(150) NOT NULL,
    Duration INT NOT NULL,     
    QuestionCount INT NOT NULL 
);

-- 4. Bảng Câu hỏi
CREATE TABLE Questions (
    QuestionID INT IDENTITY(1,1) PRIMARY KEY,
    ExamID INT FOREIGN KEY REFERENCES Exams(ExamID),
    Content NVARCHAR(MAX) NOT NULL,
    OptionA NVARCHAR(MAX) NOT NULL,
    OptionB NVARCHAR(MAX) NOT NULL,
    OptionC NVARCHAR(MAX) NOT NULL,
    OptionD NVARCHAR(MAX) NOT NULL,
    CorrectAnswer CHAR(1) CHECK (CorrectAnswer IN ('A', 'B', 'C', 'D'))
);

-- 5. Bảng Kết quả thi
CREATE TABLE Results (
    ResultID INT IDENTITY(1,1) PRIMARY KEY,
    Username VARCHAR(50) FOREIGN KEY REFERENCES Users(Username),
    ExamID INT FOREIGN KEY REFERENCES Exams(ExamID),
    Score FLOAT NOT NULL,
    CorrectCount INT NOT NULL,
    WrongCount INT NOT NULL,
    SubmitTime DATETIME DEFAULT GETDATE()
);
GO

-- THÊM DỮ LIỆU MẪU
INSERT INTO Users VALUES ('sv01', '123456', N'Đặng Quốc Khôi', 'Student', 1);
INSERT INTO Subjects VALUES (N'Lập trình Java Nâng Cao');
INSERT INTO Exams VALUES (1, N'Đề thi cuối kỳ Java', 15, 2);
INSERT INTO Questions VALUES 
(1, N'JDBC viết tắt của từ gì?', N'Java Database Connectivity', N'Java Data Core', N'Java Design Component', N'Java Data Control', 'A'),
(1, N'Lớp nào dùng để thực thi câu lệnh SQL?', N'Connection', N'DriverManager', N'PreparedStatement', N'ResultSet', 'C');
GO
-- =============================================================
--  School Control System - تحديث قاعدة البيانات (SQL Server)
--  مبني على الجداول الموجودة: Users / Students / Subjects / Grades
--  يضيف الأعمدة والجداول الناقصة فقط، ولا يحذف أي بيانات.
--  يمكن تشغيله أكثر من مرة بأمان.
-- =============================================================
USE SchoolControlDB;
GO

-- ---------- 1) إضافة الأعمدة الناقصة ----------
IF COL_LENGTH('dbo.Users', 'full_name') IS NULL
    ALTER TABLE Users ADD full_name NVARCHAR(100) NULL;
IF COL_LENGTH('dbo.Users', 'department') IS NULL
    ALTER TABLE Users ADD department NVARCHAR(100) NULL;
IF COL_LENGTH('dbo.Students', 'major') IS NULL
    ALTER TABLE Students ADD major NVARCHAR(50) NULL;
IF COL_LENGTH('dbo.Grades', 'teacher') IS NULL
    ALTER TABLE Grades ADD teacher NVARCHAR(50) NULL;
IF COL_LENGTH('dbo.Grades', 'approved') IS NULL
    ALTER TABLE Grades ADD approved BIT NOT NULL CONSTRAINT DF_Grades_approved DEFAULT 0;
GO

-- ---------- 2) دعم النص العربي (VARCHAR -> NVARCHAR) ----------
BEGIN TRY ALTER TABLE Students ALTER COLUMN full_name NVARCHAR(100) NULL; END TRY BEGIN CATCH PRINT 'Students.full_name: ' + ERROR_MESSAGE(); END CATCH
BEGIN TRY ALTER TABLE Students ALTER COLUMN class_name NVARCHAR(50) NULL; END TRY BEGIN CATCH PRINT 'Students.class_name: ' + ERROR_MESSAGE(); END CATCH
BEGIN TRY ALTER TABLE Subjects ALTER COLUMN subject_name NVARCHAR(100) NULL; END TRY BEGIN CATCH PRINT 'Subjects.subject_name: ' + ERROR_MESSAGE(); END CATCH
BEGIN TRY ALTER TABLE Subjects ALTER COLUMN department NVARCHAR(100) NULL; END TRY BEGIN CATCH PRINT 'Subjects.department: ' + ERROR_MESSAGE(); END CATCH
BEGIN TRY ALTER TABLE Grades ALTER COLUMN assessment_name NVARCHAR(30) NULL; END TRY BEGIN CATCH PRINT 'Grades.assessment_name: ' + ERROR_MESSAGE(); END CATCH
GO

-- ---------- 3) الجداول الجديدة (إن لم تكن موجودة) ----------
IF OBJECT_ID('GuardianStudents', 'U') IS NULL
CREATE TABLE GuardianStudents (
    guardianUsername NVARCHAR(50) NOT NULL,
    studentId        NVARCHAR(30) NOT NULL,   -- = Students.student_code
    PRIMARY KEY (guardianUsername, studentId)
);

IF OBJECT_ID('Attendance', 'U') IS NULL
CREATE TABLE Attendance (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    studentId  NVARCHAR(30) NOT NULL,         -- = Students.student_code
    attDate    DATE         NOT NULL,
    status     NVARCHAR(10) NOT NULL CHECK (status IN ('PRESENT', 'ABSENT', 'LATE')),
    teacher    NVARCHAR(50) NULL,
    CONSTRAINT UQ_Attendance UNIQUE (studentId, attDate)
);

IF OBJECT_ID('GradeAppeals', 'U') IS NULL
CREATE TABLE GradeAppeals (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    studentId  NVARCHAR(30)  NOT NULL,        -- = Students.student_code
    subject    NVARCHAR(100) NOT NULL,
    reason     NVARCHAR(500) NOT NULL,
    status     NVARCHAR(20)  NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Accepted', 'Rejected')),
    decision   NVARCHAR(500) NULL,
    createdAt  DATETIME      NOT NULL DEFAULT GETDATE()
);
GO

-- ---------- 4) بيانات تجريبية ----------
-- (يعمل سواء كانت أعمدة المفاتيح IDENTITY أم لا)
DECLARE @uIdentity INT = COLUMNPROPERTY(OBJECT_ID('dbo.Users'), 'user_id', 'IsIdentity');
DECLARE @sIdentity INT = COLUMNPROPERTY(OBJECT_ID('dbo.Students'), 'student_id', 'IsIdentity');
DECLARE @subIdentity INT = COLUMNPROPERTY(OBJECT_ID('dbo.Subjects'), 'subject_id', 'IsIdentity');
DECLARE @uid INT;

-- مستخدمون
DECLARE @users TABLE (username VARCHAR(50), pwd VARCHAR(50), role VARCHAR(20), full_name NVARCHAR(100), dept NVARCHAR(100));
INSERT INTO @users VALUES
    ('admin',     'admin123', 'Administrator', N'مدير الكنترول', NULL),
    ('teacher1',  'teach123', 'Teacher',       N'أ. أحمد',       N'الرياضيات'),
    ('guardian1', 'guard123', 'Guardian',      N'ولي أمر تجريبي', NULL),
    ('student1',  'stud123',  'Student',       N'محمد علي',      NULL),
    ('student2',  'stud123',  'Student',       N'سارة خالد',     NULL);

DECLARE @un VARCHAR(50), @pw VARCHAR(50), @rl VARCHAR(20), @fn NVARCHAR(100), @dp NVARCHAR(100);
DECLARE cur CURSOR LOCAL FOR SELECT username, pwd, role, full_name, dept FROM @users;
OPEN cur;
FETCH NEXT FROM cur INTO @un, @pw, @rl, @fn, @dp;
WHILE @@FETCH_STATUS = 0
BEGIN
    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = @un)
    BEGIN
    BEGIN TRY
        IF @uIdentity = 1
            INSERT INTO Users (username, password, role, full_name, department) VALUES (@un, @pw, @rl, @fn, @dp);
        ELSE
            INSERT INTO Users (user_id, username, password, role, full_name, department)
            VALUES ((SELECT ISNULL(MAX(user_id), 0) + 1 FROM Users), @un, @pw, @rl, @fn, @dp);
    END TRY
    BEGIN CATCH PRINT 'User ' + @un + ': ' + ERROR_MESSAGE(); END CATCH
    END
    FETCH NEXT FROM cur INTO @un, @pw, @rl, @fn, @dp;
END
CLOSE cur;

-- طلاب مرتبطون بحساباتهم
DECLARE @code VARCHAR(30), @cls NVARCHAR(50);
DECLARE @studs TABLE (username VARCHAR(50), code VARCHAR(30), full_name NVARCHAR(100), cls NVARCHAR(50));
INSERT INTO @studs VALUES
    ('student1', 'ST-2026-001', N'محمد علي',  N'الصف الأول'),
    ('student2', 'ST-2026-002', N'سارة خالد', N'الصف الأول');
DECLARE cur2 CURSOR LOCAL FOR SELECT username, code, full_name, cls FROM @studs;
OPEN cur2;
FETCH NEXT FROM cur2 INTO @un, @code, @fn, @cls;
WHILE @@FETCH_STATUS = 0
BEGIN
    SELECT @uid = user_id FROM Users WHERE username = @un;
    IF @uid IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Students WHERE student_code = @code)
    BEGIN
    BEGIN TRY
        IF @sIdentity = 1
            INSERT INTO Students (user_id, student_code, full_name, class_name, major) VALUES (@uid, @code, @fn, @cls, N'علمي');
        ELSE
            INSERT INTO Students (student_id, user_id, student_code, full_name, class_name, major)
            VALUES ((SELECT ISNULL(MAX(student_id), 0) + 1 FROM Students), @uid, @code, @fn, @cls, N'علمي');
    END TRY
    BEGIN CATCH PRINT 'Student ' + @code + ': ' + ERROR_MESSAGE(); END CATCH
    END
    SET @uid = NULL;
    FETCH NEXT FROM cur2 INTO @un, @code, @fn, @cls;
END
CLOSE cur2;

-- ربط ولي الأمر التجريبي بالطالب الأول
IF NOT EXISTS (SELECT 1 FROM GuardianStudents WHERE studentId = 'ST-2026-001')
    INSERT INTO GuardianStudents (guardianUsername, studentId) VALUES ('guardian1', 'ST-2026-001');

-- مواد (فقط إذا كان الجدول فارغاً)
DECLARE @subs TABLE (n INT IDENTITY(1,1), name NVARCHAR(100));
IF NOT EXISTS (SELECT 1 FROM Subjects)
BEGIN
BEGIN TRY
    INSERT INTO @subs (name) VALUES (N'الرياضيات'), (N'الفيزياء'), (N'اللغة العربية'), (N'اللغة الإنجليزية'), (N'الحاسوب');
    IF @subIdentity = 1
        INSERT INTO Subjects (subject_name, department) SELECT name, N'عام' FROM @subs ORDER BY n;
    ELSE
        INSERT INTO Subjects (subject_id, subject_name, department) SELECT n, name, N'عام' FROM @subs;
END TRY
BEGIN CATCH PRINT 'Subjects: ' + ERROR_MESSAGE(); END CATCH
END
GO

PRINT N'تم تحديث قاعدة البيانات بنجاح';

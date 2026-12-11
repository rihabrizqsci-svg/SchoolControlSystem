-- =============================================================
--  School Control System - تحديث قاعدة البيانات (SQL Server)
--  مبني على الجداول الموجودة: Users / Students / Subjects / Grades
--  يضيف الأعمدة والجداول الناقصة فقط، ولا يحذف أي بيانات.
--  يمكن تشغيله أكثر من مرة بأمان.
--  الإصدار 4: مادة خاصة لكل معلم (Subjects.teacher_username) + جدول الرسائل (Messages).
--  الإصدار 5: السنوات الدراسية والفصول (AcademicYears / SchoolTerms) وربط الدرجات والحضور بالفصل (term_id).
--  الإصدار 6: تكبير عمود كلمة المرور لتخزينها مشفرة (Hash) + جدول سجل العمليات (AuditLog).
--  الإصدار 7: توزيع الدرجات لكل فصل (GradeComponents) يحدده المدير بدل القائمة الثابتة.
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

-- ---------- 5) الإصدار 4: مادة خاصة لكل معلم + الرسائل ----------
-- كل مادة لها معلم واحد (اسم مستخدمه)
IF COL_LENGTH('dbo.Subjects', 'teacher_username') IS NULL
    ALTER TABLE Subjects ADD teacher_username NVARCHAR(50) NULL;
GO

-- الرسائل بين المعلم وولي الأمر (replyTo = رقم الرسالة الأصلية عند الرد)
IF OBJECT_ID('Messages', 'U') IS NULL
CREATE TABLE Messages (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    sender     NVARCHAR(50)   NOT NULL,     -- = Users.username
    receiver   NVARCHAR(50)   NOT NULL,     -- = Users.username
    studentId  NVARCHAR(30)   NULL,         -- = Students.student_code (الطالب موضوع الرسالة)
    title      NVARCHAR(150)  NOT NULL,
    body       NVARCHAR(2000) NOT NULL,
    sentAt     DATETIME       NOT NULL DEFAULT GETDATE(),
    isRead     BIT            NOT NULL DEFAULT 0,
    replyTo    INT            NULL REFERENCES Messages(id)
);
GO

-- إسناد مادة الرياضيات للمعلم التجريبي teacher1
UPDATE Subjects SET teacher_username = 'teacher1'
WHERE subject_name = N'الرياضيات' AND teacher_username IS NULL
  AND EXISTS (SELECT 1 FROM Users WHERE username = 'teacher1');
GO

-- ---------- 6) الإصدار 5: السنوات الدراسية والفصول ----------
IF OBJECT_ID('AcademicYears', 'U') IS NULL
CREATE TABLE AcademicYears (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    name       NVARCHAR(20) NOT NULL UNIQUE,      -- مثل 2026/2027
    isCurrent  BIT NOT NULL DEFAULT 0
);

-- اسم الجدول SchoolTerms (وليس Terms) حتى لا يتعارض مع جدول Terms قديم موجود في قاعدة البيانات
IF OBJECT_ID('SchoolTerms', 'U') IS NULL
CREATE TABLE SchoolTerms (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    yearId     INT NOT NULL REFERENCES AcademicYears(id),
    termNo     TINYINT NOT NULL CHECK (termNo IN (1, 2)),   -- 1 = الفصل الأول، 2 = الفصل الثاني
    startDate  DATE NULL,
    endDate    DATE NULL,
    isCurrent  BIT NOT NULL DEFAULT 0,
    CONSTRAINT UQ_SchoolTerms UNIQUE (yearId, termNo)
);

IF COL_LENGTH('dbo.Grades', 'term_id') IS NULL
    ALTER TABLE Grades ADD term_id INT NULL;
IF COL_LENGTH('dbo.Attendance', 'term_id') IS NULL
    ALTER TABLE Attendance ADD term_id INT NULL;
GO

-- السنة الحالية 2026/2027 بفصليها، والفصل الأول هو الحالي (إذا لم توجد أي سنة)
IF NOT EXISTS (SELECT 1 FROM AcademicYears)
BEGIN
    INSERT INTO AcademicYears (name, isCurrent) VALUES ('2026/2027', 1);
    DECLARE @y INT = SCOPE_IDENTITY();
    INSERT INTO SchoolTerms (yearId, termNo, startDate, endDate, isCurrent) VALUES (@y, 1, '2026-09-01', '2027-01-31', 1);
    INSERT INTO SchoolTerms (yearId, termNo, startDate, endDate, isCurrent) VALUES (@y, 2, '2027-02-01', '2027-06-30', 0);
END
GO

-- الدرجات والحضور القديمة (بدون فصل) تُنسب للفصل الحالي
DECLARE @t INT = (SELECT TOP 1 id FROM SchoolTerms WHERE isCurrent = 1);
IF @t IS NOT NULL
BEGIN
    UPDATE Grades SET term_id = @t WHERE term_id IS NULL;
    UPDATE Attendance SET term_id = @t WHERE term_id IS NULL;
END
GO

-- ---------- 7) تشفير كلمات المرور + سجل العمليات ----------
-- كلمة المرور المشفرة طولها حوالي 96 حرفاً، فنكبّر العمود إلى 200 (مع الحفاظ على NULL / NOT NULL)
IF COL_LENGTH('dbo.Users', 'password') < 400
BEGIN
    DECLARE @nullable NVARCHAR(10) = CASE WHEN COLUMNPROPERTY(OBJECT_ID('dbo.Users'), 'password', 'AllowsNull') = 1 THEN 'NULL' ELSE 'NOT NULL' END;
    DECLARE @sql NVARCHAR(200) = N'ALTER TABLE Users ALTER COLUMN password NVARCHAR(200) ' + @nullable;
    BEGIN TRY EXEC (@sql); END TRY BEGIN CATCH PRINT 'Users.password: ' + ERROR_MESSAGE(); END CATCH
END
GO

IF OBJECT_ID('dbo.AuditLog', 'U') IS NULL
    CREATE TABLE AuditLog (
        id       INT IDENTITY(1,1) PRIMARY KEY,
        at       DATETIME      NOT NULL CONSTRAINT DF_AuditLog_at DEFAULT GETDATE(),
        username NVARCHAR(50)  NULL,
        action   NVARCHAR(100) NOT NULL,
        details  NVARCHAR(500) NULL
    );
GO

-- ---------- 8) توزيع الدرجات لكل فصل (مكونات الدرجة ودرجة كل مكون) ----------
IF OBJECT_ID('dbo.GradeComponents', 'U') IS NULL
    CREATE TABLE GradeComponents (
        id         INT IDENTITY(1,1) PRIMARY KEY,
        term_id    INT           NOT NULL,              -- الفصل (SchoolTerms.id)
        name       NVARCHAR(30)  NOT NULL,              -- اسم المكون، مثل: أعمال السنة
        max_mark   DECIMAL(5,2)  NOT NULL,              -- درجة المكون، ومجموع مكونات الفصل = 100
        is_final   BIT           NOT NULL CONSTRAINT DF_GradeComponents_final DEFAULT 0, -- الامتحان النهائي (قاعدة 40%)
        sort_order INT           NOT NULL CONSTRAINT DF_GradeComponents_sort DEFAULT 0
    );
GO

-- الأسماء القديمة في جدول الدرجات (COURSEWORK / MIDTERM / FINAL) تتحول للأسماء العربية
UPDATE Grades SET assessment_name = N'الامتحان النصفي'  WHERE assessment_name LIKE '%mid%';
UPDATE Grades SET assessment_name = N'الامتحان النهائي' WHERE assessment_name LIKE '%final%';
UPDATE Grades SET assessment_name = N'أعمال السنة'      WHERE assessment_name LIKE '%course%' OR assessment_name LIKE '%work%';
GO

-- كل فصل ليس له توزيع يأخذ التوزيع الافتراضي (20 / 30 / 50)، ويستطيع المدير تغييره من البرنامج
INSERT INTO GradeComponents (term_id, name, max_mark, is_final, sort_order)
SELECT t.id, d.name, d.max_mark, d.is_final, d.sort_order
FROM SchoolTerms t
CROSS JOIN (VALUES (N'أعمال السنة', 20, 0, 1), (N'الامتحان النصفي', 30, 0, 2), (N'الامتحان النهائي', 50, 1, 3))
     d(name, max_mark, is_final, sort_order)
WHERE NOT EXISTS (SELECT 1 FROM GradeComponents c WHERE c.term_id = t.id);
GO

PRINT N'تم تحديث قاعدة البيانات بنجاح';

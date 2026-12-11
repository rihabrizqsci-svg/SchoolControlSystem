-- =============================================================
--  School Control System - بيانات تجريبية للعرض (Sprint 3)
--  شغّل هذا الملف بعد SchoolControlDB.sql حتى تظهر بيانات في لوحة التحكم والتقارير.
--  الإصدار 4: معلم لكل مادة، وولي أمر له أكثر من ابن، ورسائل تجريبية.
--  الإصدار 5: كل الدرجات والحضور التجريبية تُنسب للفصل الحالي.
--  آمن للتشغيل أكثر من مرة: لا يضيف أي سجل موجود مسبقاً.
-- =============================================================
USE SchoolControlDB;
GO
SET NOCOUNT ON;

DECLARE @uIdentity INT = COLUMNPROPERTY(OBJECT_ID('dbo.Users'), 'user_id', 'IsIdentity');
DECLARE @sIdentity INT = COLUMNPROPERTY(OBJECT_ID('dbo.Students'), 'student_id', 'IsIdentity');
DECLARE @gIdentity INT = COLUMNPROPERTY(OBJECT_ID('dbo.Grades'), 'grade_id', 'IsIdentity');

-- ---------- 1) عشرة طلاب في صفين ----------
DECLARE @names TABLE (n INT, full_name NVARCHAR(100), cls NVARCHAR(50));
INSERT INTO @names VALUES
    (1, N'محمد علي', N'الصف الأول'), (2, N'سارة خالد', N'الصف الأول'), (3, N'أحمد سالم', N'الصف الأول'),
    (4, N'فاطمة عمر', N'الصف الأول'), (5, N'يوسف إبراهيم', N'الصف الأول'), (6, N'مريم حسن', N'الصف الثاني'),
    (7, N'علي منصور', N'الصف الثاني'), (8, N'هدى محمود', N'الصف الثاني'), (9, N'خالد عبدالله', N'الصف الثاني'),
    (10, N'نور الهدى صالح', N'الصف الثاني');

DECLARE @i INT = 1, @un VARCHAR(50), @code VARCHAR(30), @fn NVARCHAR(100), @cls NVARCHAR(50), @uid INT;
WHILE @i <= 10
BEGIN
    SELECT @fn = full_name, @cls = cls FROM @names WHERE n = @i;
    SET @un = 'student' + CAST(@i AS VARCHAR(5));
    SET @code = 'ST-2026-' + RIGHT('00' + CAST(@i AS VARCHAR(5)), 3);

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = @un)
    BEGIN
        IF @uIdentity = 1
            INSERT INTO Users (username, password, role, full_name) VALUES (@un, 'stud123', 'Student', @fn);
        ELSE
            INSERT INTO Users (user_id, username, password, role, full_name)
            VALUES ((SELECT ISNULL(MAX(user_id), 0) + 1 FROM Users), @un, 'stud123', 'Student', @fn);
    END
    SELECT @uid = user_id FROM Users WHERE username = @un;

    IF NOT EXISTS (SELECT 1 FROM Students WHERE student_code = @code)
    BEGIN
        IF @sIdentity = 1
            INSERT INTO Students (user_id, student_code, full_name, class_name, major) VALUES (@uid, @code, @fn, @cls, N'علمي');
        ELSE
            INSERT INTO Students (student_id, user_id, student_code, full_name, class_name, major)
            VALUES ((SELECT ISNULL(MAX(student_id), 0) + 1 FROM Students), @uid, @code, @fn, @cls, N'علمي');
    END
    SET @i += 1;
END

-- ---------- 2) الدرجات: كل طالب × كل مادة × 3 مكونات (حسب التوزيع الافتراضي 20 / 30 / 50) ----------
-- كل المواد معتمدة ما عدا "الحاسوب" (تبقى بانتظار الاعتماد لعرضها في صفحة الاعتماد)
DECLARE @todo TABLE (rn INT IDENTITY(1,1), student_id INT, subject_id INT, comp NVARCHAR(30), score DECIMAL(5,2), approved BIT);
INSERT INTO @todo (student_id, subject_id, comp, score, approved)
SELECT s.student_id, sub.subject_id, c.comp,
       c.minv + ABS(CHECKSUM(s.student_code + sub.subject_name + c.comp)) % (c.maxv - c.minv + 1),
       CASE WHEN sub.subject_name = N'الحاسوب' THEN 0 ELSE 1 END
FROM Students s
CROSS JOIN Subjects sub
CROSS JOIN (VALUES (N'أعمال السنة', 10, 20), (N'الامتحان النصفي', 12, 30), (N'الامتحان النهائي', 15, 50)) c(comp, minv, maxv)
WHERE s.student_code LIKE 'ST-2026-%'
  AND NOT EXISTS (SELECT 1 FROM Grades g WHERE g.student_id = s.student_id AND g.subject_id = sub.subject_id
                                          AND g.assessment_name = c.comp);

DECLARE @r INT = 1, @max INT = (SELECT ISNULL(MAX(rn), 0) FROM @todo);
WHILE @r <= @max
BEGIN
    IF @gIdentity = 1
        INSERT INTO Grades (student_id, subject_id, assessment_name, score, teacher, approved)
        SELECT student_id, subject_id, comp, score, 'teacher1', approved FROM @todo WHERE rn = @r;
    ELSE
        INSERT INTO Grades (grade_id, student_id, subject_id, assessment_name, score, teacher, approved)
        SELECT (SELECT ISNULL(MAX(grade_id), 0) + 1 FROM Grades), student_id, subject_id, comp, score, 'teacher1', approved
        FROM @todo WHERE rn = @r;
    SET @r += 1;
END

-- ---------- 3) الحضور: آخر 10 أيام ----------
INSERT INTO Attendance (studentId, attDate, status, teacher)
SELECT s.student_code, d.dt,
       CASE WHEN ABS(CHECKSUM(s.student_code + CONVERT(VARCHAR(10), d.dt, 120))) % 100 < 82 THEN 'PRESENT'
            WHEN ABS(CHECKSUM(s.student_code + CONVERT(VARCHAR(10), d.dt, 120))) % 100 < 93 THEN 'ABSENT'
            ELSE 'LATE' END,
       'teacher1'
FROM Students s
CROSS JOIN (SELECT CAST(DATEADD(DAY, -v.n, GETDATE()) AS DATE) AS dt
            FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10)) v(n)) d
WHERE s.student_code LIKE 'ST-2026-%'
  AND NOT EXISTS (SELECT 1 FROM Attendance a WHERE a.studentId = s.student_code AND a.attDate = d.dt);

-- ---------- 4) تظلمان قيد المراجعة ----------
IF NOT EXISTS (SELECT 1 FROM GradeAppeals WHERE studentId = 'ST-2026-003')
    INSERT INTO GradeAppeals (studentId, subject, reason, status)
    VALUES ('ST-2026-003', N'الرياضيات', N'أرجو مراجعة درجة الامتحان النهائي، أعتقد أن هناك خطأ في الجمع', 'Pending');
IF NOT EXISTS (SELECT 1 FROM GradeAppeals WHERE studentId = 'ST-2026-007')
    INSERT INTO GradeAppeals (studentId, subject, reason, status)
    VALUES ('ST-2026-007', N'الفيزياء', N'لم تُحتسب درجة المشروع ضمن أعمال السنة', 'Pending');
-- ---------- 5) المعلمون: لكل مادة معلم خاص بها ----------
DECLARE @t TABLE (n INT IDENTITY(1,1), username VARCHAR(50), full_name NVARCHAR(100), subject NVARCHAR(100));
INSERT INTO @t (username, full_name, subject) VALUES
    ('teacher1', N'أ. أحمد',          N'الرياضيات'),
    ('teacher2', N'أ. فاطمة سالم',    N'الفيزياء'),
    ('teacher3', N'أ. خالد عمر',      N'اللغة العربية'),
    ('teacher4', N'أ. سعاد علي',      N'اللغة الإنجليزية'),
    ('teacher5', N'أ. عمر محمد',      N'الحاسوب');
DECLARE @k INT = 1, @tu VARCHAR(50), @tn NVARCHAR(100), @ts NVARCHAR(100);
WHILE @k <= 5
BEGIN
    SELECT @tu = username, @tn = full_name, @ts = subject FROM @t WHERE n = @k;
    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = @tu)
    BEGIN
        IF @uIdentity = 1
            INSERT INTO Users (username, password, role, full_name, department) VALUES (@tu, 'teach123', 'Teacher', @tn, @ts);
        ELSE
            INSERT INTO Users (user_id, username, password, role, full_name, department)
            VALUES ((SELECT ISNULL(MAX(user_id), 0) + 1 FROM Users), @tu, 'teach123', 'Teacher', @tn, @ts);
    END
    UPDATE Subjects SET teacher_username = @tu WHERE subject_name = @ts AND teacher_username IS NULL;
    SET @k += 1;
END

-- الدرجات التجريبية تُنسب لمعلم كل مادة
UPDATE g SET g.teacher = sub.teacher_username
FROM Grades g JOIN Subjects sub ON sub.subject_id = g.subject_id
WHERE sub.teacher_username IS NOT NULL AND g.teacher = 'teacher1';

-- ---------- 6) أولياء الأمور: ولي أمر له أكثر من ابن ----------
IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'guardian2')
BEGIN
    IF @uIdentity = 1
        INSERT INTO Users (username, password, role, full_name) VALUES ('guardian2', 'guard123', 'Guardian', N'سالم إبراهيم');
    ELSE
        INSERT INTO Users (user_id, username, password, role, full_name)
        VALUES ((SELECT ISNULL(MAX(user_id), 0) + 1 FROM Users), 'guardian2', 'guard123', 'Guardian', N'سالم إبراهيم');
END

-- guardian1 له ثلاثة أبناء، و guardian2 له ابنان
INSERT INTO GuardianStudents (guardianUsername, studentId)
SELECT v.guardian, v.code
FROM (VALUES ('guardian1', 'ST-2026-001'), ('guardian1', 'ST-2026-002'), ('guardian1', 'ST-2026-006'),
             ('guardian2', 'ST-2026-004'), ('guardian2', 'ST-2026-005')) v(guardian, code)
WHERE EXISTS (SELECT 1 FROM Students s WHERE s.student_code = v.code)
  AND NOT EXISTS (SELECT 1 FROM GuardianStudents g WHERE g.studentId = v.code);

-- ---------- 7) رسائل تجريبية بين المعلمين وولي الأمر ----------
IF NOT EXISTS (SELECT 1 FROM Messages)
BEGIN
    INSERT INTO Messages (sender, receiver, studentId, title, body, sentAt, isRead)
    VALUES ('teacher1', 'guardian1', 'ST-2026-001', N'مستوى محمد في الرياضيات',
            N'السلام عليكم، أود إبلاغكم أن محمد يحتاج إلى مراجعة إضافية في المنزل قبل الامتحان النهائي. نرجو متابعته.',
            DATEADD(DAY, -2, GETDATE()), 1);
    DECLARE @first INT = SCOPE_IDENTITY();

    INSERT INTO Messages (sender, receiver, studentId, title, body, sentAt, isRead, replyTo)
    VALUES ('guardian1', 'teacher1', 'ST-2026-001', N'رد: مستوى محمد في الرياضيات',
            N'وعليكم السلام، شكراً على المتابعة. سنخصص له وقتاً يومياً للمراجعة، وهل يمكن إرسال تمارين إضافية؟',
            DATEADD(DAY, -1, GETDATE()), 0, @first);

    INSERT INTO Messages (sender, receiver, studentId, title, body, sentAt, isRead)
    VALUES ('teacher2', 'guardian1', 'ST-2026-002', N'تأخر سارة في الحضور',
            N'نلاحظ تأخر سارة عن الحصة الأولى في الأيام الأخيرة، نرجو الاهتمام بموعد الحضور.',
            DATEADD(HOUR, -5, GETDATE()), 0);
END
-- ---------- 8) ربط البيانات التجريبية بالفصل الحالي ----------
DECLARE @cur INT = (SELECT TOP 1 id FROM SchoolTerms WHERE isCurrent = 1);
IF @cur IS NOT NULL
BEGIN
    UPDATE Grades SET term_id = @cur WHERE term_id IS NULL;
    UPDATE Attendance SET term_id = @cur WHERE term_id IS NULL;
END
GO

PRINT N'تمت إضافة البيانات التجريبية بنجاح';

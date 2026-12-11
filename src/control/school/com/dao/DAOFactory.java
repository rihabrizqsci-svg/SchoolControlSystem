package control.school.com.dao;

import control.school.com.dao.impl.AcademicDAOImpl;
import control.school.com.dao.impl.AppealDAOImpl;
import control.school.com.dao.impl.AttendanceDAOImpl;
import control.school.com.dao.impl.AuditDAOImpl;
import control.school.com.dao.impl.BackupDAOImpl;
import control.school.com.dao.impl.GradeDAOImpl;
import control.school.com.dao.impl.GradeSchemeDAOImpl;
import control.school.com.dao.impl.MessageDAOImpl;
import control.school.com.dao.impl.StudentDAOImpl;
import control.school.com.dao.impl.SubjectDAOImpl;
import control.school.com.dao.impl.UserDAOImpl;

/**
 * <b>نمط التصميم Factory:</b> المكان الوحيد الذي يعرف كلاسات التنفيذ ({@code *DAOImpl}).
 * <p>بقية البرنامج يتعامل مع الواجهات ({@link UserDAO}، {@link StudentDAO}...) فقط
 * (Programming to an Interface)، فلو تغيرت قاعدة البيانات نغير هذا الكلاس فقط.</p>
 */
// OOP: Interface + Polymorphism — الدوال ترجع نوع الواجهة، والكائن الفعلي من كلاس التنفيذ
public final class DAOFactory {

    private static final UserDAO USER_DAO = new UserDAOImpl();
    private static final StudentDAO STUDENT_DAO = new StudentDAOImpl();
    private static final SubjectDAO SUBJECT_DAO = new SubjectDAOImpl();
    private static final GradeDAO GRADE_DAO = new GradeDAOImpl();
    private static final AttendanceDAO ATTENDANCE_DAO = new AttendanceDAOImpl();
    private static final AppealDAO APPEAL_DAO = new AppealDAOImpl();
    private static final MessageDAO MESSAGE_DAO = new MessageDAOImpl();
    private static final AcademicDAO ACADEMIC_DAO = new AcademicDAOImpl();
    private static final BackupDAO BACKUP_DAO = new BackupDAOImpl();
    private static final AuditDAO AUDIT_DAO = new AuditDAOImpl();
    private static final GradeSchemeDAO GRADE_SCHEME_DAO = new GradeSchemeDAOImpl();

    private DAOFactory() {
    }

    public static UserDAO getUserDAO() { return USER_DAO; }
    public static StudentDAO getStudentDAO() { return STUDENT_DAO; }
    public static SubjectDAO getSubjectDAO() { return SUBJECT_DAO; }
    public static GradeDAO getGradeDAO() { return GRADE_DAO; }
    public static AttendanceDAO getAttendanceDAO() { return ATTENDANCE_DAO; }
    public static AppealDAO getAppealDAO() { return APPEAL_DAO; }
    public static MessageDAO getMessageDAO() { return MESSAGE_DAO; }
    public static AcademicDAO getAcademicDAO() { return ACADEMIC_DAO; }
    public static BackupDAO getBackupDAO() { return BACKUP_DAO; }
    public static AuditDAO getAuditDAO() { return AUDIT_DAO; }
    public static GradeSchemeDAO getGradeSchemeDAO() { return GRADE_SCHEME_DAO; }
}

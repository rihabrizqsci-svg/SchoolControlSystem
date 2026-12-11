package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.DbUtil;
import control.school.com.dao.SubjectDAO;
import control.school.com.dao.UserDAO;
import control.school.com.model.academic.Subject;
import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.UserAccount;
import control.school.com.service.security.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

/**
 * خدمة المعلمين والمواد: إضافة معلم مع مادته الخاصة، وتغيير مادة المعلم، وحذفه.
 * <p>القاعدة: كل مادة لها معلم واحد، والمعلم لا يرصد إلا درجات مواده.</p>
 */
public class TeacherService extends BaseService {

    private final UserDAO userDAO = DAOFactory.getUserDAO();
    private final SubjectDAO subjectDAO = DAOFactory.getSubjectDAO();

    /**
     * صف في جدول المعلمين.
     *
     * @param username اسم المستخدم
     * @param fullName الاسم الكامل
     * @param subjects المواد المسندة له
     */
    public record TeacherRow(String username, String fullName, List<String> subjects) {
        /** @return المواد مفصولة بفاصلة */
        public String subjectsText() {
            return subjects.isEmpty() ? "— لم تُسند مادة —" : String.join("، ", subjects);
        }
    }

    /** @return كل المعلمين مع موادهم */
    public List<TeacherRow> getTeachers() throws ServiceException {
        return execute(() -> {
            List<TeacherRow> rows = new ArrayList<>();
            for (UserAccount u : userDAO.findByRole(Role.TEACHER)) {
                rows.add(new TeacherRow(u.username(), u.fullName() == null ? u.username() : u.fullName(),
                        subjectDAO.findSubjectsOfTeacher(u.username())));
            }
            return rows;
        });
    }

    /** @return كل المواد مع معلميها */
    public List<Subject> getSubjects() throws ServiceException {
        return execute(subjectDAO::findAll);
    }

    /**
     * يضيف معلماً جديداً ويسند له مادته (في معاملة واحدة).
     * إذا كانت المادة غير موجودة تُضاف تلقائياً.
     *
     * @param fullName    الاسم الكامل
     * @param username    اسم المستخدم
     * @param password    كلمة المرور
     * @param subjectName المادة الخاصة به
     * @throws ValidationException إذا كانت البيانات ناقصة أو المادة مسندة لمعلم آخر
     */
    public void addTeacher(String fullName, String username, String password, String subjectName)
            throws ValidationException, ServiceException {
        new UserService().validateNewAccount(username, password, fullName);
        String subject = requireSubject(subjectName);
        checkSubjectFree(subject, null);
        execute(() -> DbUtil.inTransaction(conn -> {
            userDAO.insert(username.trim(), PasswordHasher.hash(password), Role.TEACHER, fullName.trim(), subject);
            subjectDAO.assignTeacher(subjectIdOrCreate(subject), username.trim());
            return null;
        }));
        AuditService.log("إضافة معلم", username.trim() + " — مادة " + subject);
    }

    /**
     * يغير مادة المعلم: يلغي إسناد مواده السابقة ويسند له المادة الجديدة.
     *
     * @throws ValidationException إذا كانت المادة مسندة لمعلم آخر
     */
    public void changeSubject(String teacherUsername, String subjectName) throws ValidationException, ServiceException {
        String subject = requireSubject(subjectName);
        checkSubjectFree(subject, teacherUsername);
        execute(() -> DbUtil.inTransaction(conn -> {
            subjectDAO.unassignAll(teacherUsername);
            subjectDAO.assignTeacher(subjectIdOrCreate(subject), teacherUsername);
            userDAO.updateDepartment(teacherUsername, subject);
            return null;
        }));
        AuditService.log("تغيير مادة معلم", teacherUsername + " ← " + subject);
    }

    /** يحذف المعلم ويلغي إسناد مواده (المواد ودرجاتها تبقى). */
    public void deleteTeacher(String teacherUsername) throws ValidationException, ServiceException {
        new UserService().deleteUser(teacherUsername);
    }

    private static String requireSubject(String subjectName) throws ValidationException {
        if (subjectName == null || subjectName.isBlank()) {
            throw new ValidationException("الرجاء اختيار مادة المعلم أو كتابة اسم مادة جديدة");
        }
        return subjectName.trim();
    }

    // المادة يجب ألا تكون مسندة لمعلم آخر
    private void checkSubjectFree(String subject, String allowedTeacher) throws ValidationException, ServiceException {
        Subject existing = execute(() -> subjectDAO.findByName(subject));
        if (existing != null && existing.isAssigned() && !existing.teacherUsername().equals(allowedTeacher)) {
            throw new ValidationException("مادة " + subject + " مسندة للمعلم " + existing.teacherUsername()
                    + ".\nكل مادة لها معلم واحد؛ غيّر مادة ذلك المعلم أولاً أو اختر مادة أخرى.");
        }
    }

    private int subjectIdOrCreate(String subject) throws java.sql.SQLException {
        Integer id = subjectDAO.findSubjectId(subject);
        return id != null ? id : subjectDAO.insert(subject);
    }
}

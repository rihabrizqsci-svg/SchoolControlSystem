package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.SubjectDAO;
import control.school.com.dao.UserDAO;
import control.school.com.model.enums.Role;
import control.school.com.model.exception.AuthenticationException;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Administrator;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Student;
import control.school.com.model.user.StudentProfile;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.model.user.UserAccount;
import control.school.com.model.user.UserFactory;
import control.school.com.service.security.PasswordHasher;

/**
 * خدمة تسجيل الدخول (Use Case 1: Login).
 */
public class AuthService extends BaseService {

    private final UserDAO userDAO = DAOFactory.getUserDAO();
    private final SubjectDAO subjectDAO = DAOFactory.getSubjectDAO();

    /**
     * يتحقق من بيانات الدخول وينشئ كائن المستخدم المناسب عبر {@link UserFactory}.
     *
     * @param username اسم المستخدم
     * @param password كلمة المرور
     * @return المستخدم (Administrator أو Teacher أو Student أو Guardian)
     * @throws AuthenticationException إذا كانت البيانات ناقصة أو غير صحيحة
     * @throws ServiceException        عند فشل قاعدة البيانات
     */
    public User login(String username, String password) throws AuthenticationException, ServiceException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthenticationException("الرجاء إدخال اسم المستخدم وكلمة المرور");
        }
        UserAccount account = execute(() -> userDAO.findByUsername(username.trim()));
        if (account == null || !PasswordHasher.matches(password, account.password())) {
            AuditService.log(username.trim(), "محاولة دخول فاشلة", "كلمة مرور خاطئة");
            throw new AuthenticationException("اسم المستخدم أو كلمة المرور غير صحيحة");
        }
        if (!PasswordHasher.isHashed(account.password())) {
            // تحويل كلمة المرور القديمة غير المشفرة إلى مشفرة تلقائياً عند أول دخول
            try {
                userDAO.resetPassword(account.username(), PasswordHasher.hash(password));
            } catch (Exception e) {
                System.out.println("Password not upgraded: " + e.getMessage());
            }
        }
        StudentProfile profile = account.role() == Role.STUDENT
                ? execute(() -> userDAO.findStudentProfile(account.userId()))
                : null;
        User user = UserFactory.create(account, profile);
        Session.start(user);
        AuditService.log("تسجيل دخول", account.role() == null ? "" : account.role().getArabic());
        if (user instanceof Teacher teacher) {
            // كل معلم يرى مواده فقط
            teacher.setSubjects(execute(() -> subjectDAO.findSubjectsOfTeacher(teacher.getUsername())));
        }
        return user;
    }
}

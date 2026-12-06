package control.school.com.application;

import control.school.com.dataaccess.UserDAO;
import control.school.com.domain.*;

/**
 * خدمة تسجيل الدخول (Use Case 1: Login).
 */
public class AuthService extends BaseService {

    private final UserDAO userDAO = new UserDAO();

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
        UserAccount account = execute(() -> userDAO.findByCredentials(username.trim(), password));
        if (account == null) {
            throw new AuthenticationException("اسم المستخدم أو كلمة المرور غير صحيحة");
        }
        StudentProfile profile = account.role() == Role.STUDENT
                ? execute(() -> userDAO.findStudentProfile(account.userId()))
                : null;
        return UserFactory.create(account, profile);
    }
}

package control.school.com.application;

import control.school.com.dataaccess.UserDAO;
import control.school.com.domain.Role;
import control.school.com.domain.ServiceException;
import control.school.com.domain.UserAccount;
import control.school.com.domain.ValidationException;

import java.util.ArrayList;
import java.util.List;

/**
 * خدمة إدارة المستخدمين والصلاحيات (Use Case 2).
 */
public class UserService extends BaseService {

    private final UserDAO userDAO = new UserDAO();

    /** @return كل الحسابات */
    public List<UserAccount> getAllUsers() throws ServiceException {
        return execute(userDAO::findAll);
    }

    /** @return أسماء مستخدمي دور معين */
    public List<String> getUsernames(Role role) throws ServiceException {
        List<String> names = new ArrayList<>();
        for (UserAccount u : getAllUsers()) {
            if (u.role() == role) names.add(u.username());
        }
        return names;
    }

    /**
     * يضيف حساب مدير أو معلم أو ولي أمر بعد التحقق من البيانات.
     *
     * @throws ValidationException إذا كانت البيانات ناقصة أو الدور طالباً
     */
    public void addUser(String username, String password, String fullName, Role role, String department)
            throws ValidationException, ServiceException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()
                || fullName == null || fullName.isBlank()) {
            throw new ValidationException("اسم المستخدم وكلمة المرور والاسم الكامل حقول إجبارية");
        }
        if (password.length() < 4) {
            throw new ValidationException("كلمة المرور يجب أن تكون 4 أحرف على الأقل");
        }
        if (role == Role.STUDENT) {
            throw new ValidationException("حسابات الطلاب تُضاف من صفحة الطلاب");
        }
        execute(() -> {
            userDAO.insert(username.trim(), password, role, fullName.trim(), department);
            return null;
        });
    }

    /**
     * يحذف حساباً (ما عدا حسابات الطلاب).
     *
     * @throws ValidationException إذا كان الحساب لطالب
     */
    public void deleteUser(String username) throws ValidationException, ServiceException {
        if (execute(() -> userDAO.isStudentAccount(username))) {
            throw new ValidationException("هذا حساب طالب، احذفه من صفحة الطلاب");
        }
        execute(() -> {
            userDAO.delete(username);
            return null;
        });
    }
}

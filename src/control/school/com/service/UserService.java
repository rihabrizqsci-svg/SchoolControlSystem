package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.DbUtil;
import control.school.com.dao.UserDAO;
import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.user.User;
import control.school.com.model.user.UserAccount;
import control.school.com.service.security.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

/**
 * خدمة إدارة المستخدمين والصلاحيات وكلمات المرور (Use Case 2).
 */
public class UserService extends BaseService {

    /** أقل طول مسموح لكلمة المرور الجديدة */
    public static final int MIN_PASSWORD_LENGTH = 6;

    private final UserDAO userDAO = DAOFactory.getUserDAO();

    /** @return كل الحسابات */
    public List<UserAccount> getAllUsers() throws ServiceException {
        return execute(userDAO::findAll);
    }

    /** @return حسابات دور معين */
    public List<UserAccount> getUsers(Role role) throws ServiceException {
        return execute(() -> userDAO.findByRole(role));
    }

    /** @return أسماء مستخدمي دور معين */
    public List<String> getUsernames(Role role) throws ServiceException {
        List<String> names = new ArrayList<>();
        for (UserAccount u : getUsers(role)) names.add(u.username());
        return names;
    }

    /** @return قائمة المستخدمين لشاشة الدخول (بدون كلمات المرور) */
    public List<UserAccount> getLoginList() throws ServiceException {
        return execute(userDAO::findLoginList);
    }

    /**
     * يضيف حساب مدير أو ولي أمر بعد التحقق من البيانات.
     *
     * @throws ValidationException إذا كانت البيانات ناقصة أو الدور طالباً/معلماً
     */
    public void addUser(String username, String password, String fullName, Role role, String department)
            throws ValidationException, ServiceException {
        validateNewAccount(username, password, fullName);
        if (role == Role.STUDENT) {
            throw new ValidationException("حسابات الطلاب تُضاف من صفحة الطلاب");
        }
        if (role == Role.TEACHER) {
            throw new ValidationException("حسابات المعلمين تُضاف من صفحة المعلمين والمواد");
        }
        execute(() -> {
            userDAO.insert(username.trim(), PasswordHasher.hash(password), role, fullName.trim(), department);
            return null;
        });
        AuditService.log("إضافة مستخدم", username.trim() + " (" + role.getArabic() + ")");
    }

    /**
     * يتحقق من بيانات حساب جديد (يستخدمها أيضاً {@link TeacherService}).
     *
     * @throws ValidationException إذا كانت البيانات ناقصة أو اسم المستخدم مكرراً
     */
    void validateNewAccount(String username, String password, String fullName)
            throws ValidationException, ServiceException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()
                || fullName == null || fullName.isBlank()) {
            throw new ValidationException("اسم المستخدم وكلمة المرور والاسم الكامل حقول إجبارية");
        }
        if (username.trim().contains(" ")) {
            throw new ValidationException("اسم المستخدم يجب ألا يحتوي على مسافات");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("كلمة المرور يجب أن تكون " + MIN_PASSWORD_LENGTH + " أحرف على الأقل");
        }
        if (execute(() -> userDAO.exists(username.trim()))) {
            throw new ValidationException("اسم المستخدم \"" + username.trim() + "\" مستخدم مسبقاً");
        }
    }

    /**
     * يغير كلمة مرور المستخدم الحالي (شاشة تغيير كلمة المرور).
     *
     * @param user        المستخدم الذي سجل الدخول
     * @param current     كلمة المرور الحالية
     * @param newPassword كلمة المرور الجديدة
     * @param confirm     تأكيد كلمة المرور الجديدة
     * @throws ValidationException إذا كانت الحالية خاطئة أو الجديدة غير مقبولة
     */
    public void changePassword(User user, String current, String newPassword, String confirm)
            throws ValidationException, ServiceException {
        if (current == null || current.isEmpty()) {
            throw new ValidationException("الرجاء إدخال كلمة المرور الحالية");
        }
        checkNewPassword(newPassword, confirm);
        if (newPassword.equals(current)) {
            throw new ValidationException("كلمة المرور الجديدة يجب أن تختلف عن الحالية");
        }
        UserAccount account = execute(() -> userDAO.findByUsername(user.getUsername()));
        if (account == null || !PasswordHasher.matches(current, account.password())) {
            throw new ValidationException("كلمة المرور الحالية غير صحيحة");
        }
        String hashed = PasswordHasher.hash(newPassword);
        execute(() -> {
            userDAO.resetPassword(user.getUsername(), hashed);
            return null;
        });
        AuditService.log("تغيير كلمة المرور", user.getUsername());
        user.setPassword(hashed);
    }

    /**
     * يعيد المدير تعيين كلمة مرور أي حساب.
     *
     * @throws ValidationException إذا كانت الكلمة الجديدة غير مقبولة
     */
    public void resetPassword(String username, String newPassword, String confirm)
            throws ValidationException, ServiceException {
        checkNewPassword(newPassword, confirm);
        execute(() -> {
            userDAO.resetPassword(username, PasswordHasher.hash(newPassword));
            return null;
        });
        AuditService.log("إعادة تعيين كلمة مرور", username);
    }

    private static void checkNewPassword(String newPassword, String confirm) throws ValidationException {
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("كلمة المرور الجديدة يجب أن تكون " + MIN_PASSWORD_LENGTH + " أحرف على الأقل");
        }
        if (!newPassword.equals(confirm)) {
            throw new ValidationException("كلمة المرور الجديدة وتأكيدها غير متطابقين");
        }
    }

    /**
     * يقيس قوة كلمة المرور (للمؤشر في شاشة تغيير كلمة المرور).
     *
     * @return من 0 (ضعيفة جداً) إلى 4 (قوية)
     */
    public static int passwordStrength(String password) {
        if (password == null || password.isEmpty()) return 0;
        int score = 0;
        if (password.length() >= MIN_PASSWORD_LENGTH) score++;
        if (password.length() >= 10) score++;
        if (password.chars().anyMatch(Character::isDigit) && password.chars().anyMatch(Character::isLetter)) score++;
        if (password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) score++;
        return score;
    }

    /**
     * يحذف حساباً (ما عدا حسابات الطلاب، ويلغي إسناد مواد المعلم).
     *
     * @throws ValidationException إذا كان الحساب لطالب
     */
    public void deleteUser(String username) throws ValidationException, ServiceException {
        if (execute(() -> userDAO.isStudentAccount(username))) {
            throw new ValidationException("هذا حساب طالب، احذفه من صفحة الطلاب");
        }
        execute(() -> DbUtil.inTransaction(conn -> {
            DAOFactory.getSubjectDAO().unassignAll(username);
            userDAO.delete(username);
            return null;
        }));
        AuditService.log("حذف مستخدم", username);
    }
}

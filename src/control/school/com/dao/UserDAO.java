package control.school.com.dao;

import control.school.com.model.enums.Role;
import control.school.com.model.user.StudentProfile;
import control.school.com.model.user.UserAccount;

import java.sql.SQLException;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى جدول المستخدمين {@code Users}.
 * <p>طبقة الخدمات تتعامل مع هذه الواجهة فقط، والتنفيذ الفعلي على SQL Server في
 * {@link control.school.com.dao.impl.UserDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات (Abstraction): الخدمات لا تعرف تفاصيل SQL
public interface UserDAO {


    /** @return الحساب باسم المستخدم، أو {@code null} */
    UserAccount findByUsername(String username) throws SQLException;

    /** @return البيانات الأكاديمية لحساب طالب، أو {@code null} */
    StudentProfile findStudentProfile(int userId) throws SQLException;

    /** @return كل الحسابات مرتبة حسب الدور */
    List<UserAccount> findAll() throws SQLException;

    /** @return حسابات دور معين */
    List<UserAccount> findByRole(Role role) throws SQLException;

    /** @return أسماء المستخدمين لقائمة شاشة الدخول (بدون كلمات المرور) */
    List<UserAccount> findLoginList() throws SQLException;

    /** يضيف حساباً جديداً. */
    void insert(String username, String password, Role role, String fullName, String department) throws SQLException;

    /** @return {@code true} إذا كان اسم المستخدم موجوداً */
    boolean exists(String username) throws SQLException;

    /** @return {@code true} إذا كان الحساب مرتبطاً بسجل طالب */
    boolean isStudentAccount(String username) throws SQLException;


    /** يعيد تعيين كلمة المرور (من المدير). */
    void resetPassword(String username, String newPassword) throws SQLException;

    /** يحدّث عمود القسم (للمعلم: اسم مادته). */
    void updateDepartment(String username, String department) throws SQLException;

    /** يحذف حساباً باسم المستخدم. */
    void delete(String username) throws SQLException;

    /** @return عدد الحسابات */
    int count() throws SQLException;
}

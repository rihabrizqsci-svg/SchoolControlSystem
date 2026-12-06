package control.school.com.dataaccess;

import control.school.com.domain.Role;
import control.school.com.domain.StudentProfile;
import control.school.com.domain.UserAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * الوصول لجدول {@code Users(user_id, username, password, role, full_name, department)}.
 */
public class UserDAO {

    private static final String SELECT = "SELECT user_id, username, password, role, full_name, department FROM Users ";

    private UserAccount map(ResultSet rs) throws SQLException {
        return new UserAccount(rs.getInt("user_id"), rs.getString("username"), rs.getString("password"),
                Role.fromDb(rs.getString("role")), rs.getString("full_name"), rs.getString("department"));
    }

    /**
     * يبحث عن حساب باسم المستخدم وكلمة المرور.
     *
     * @return الحساب، أو {@code null} إذا كانت البيانات غير صحيحة
     */
    public UserAccount findByCredentials(String username, String password) throws SQLException {
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT + "WHERE username = ? AND password = ?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * يجلب البيانات الأكاديمية لحساب طالب.
     *
     * @param userId رقم المستخدم
     * @return بيانات الطالب، أو {@code null} إذا لم يوجد سجل
     */
    public StudentProfile findStudentProfile(int userId) throws SQLException {
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT student_code, full_name, class_name, major FROM Students WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new StudentProfile(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)) : null;
            }
        }
    }

    /** @return كل الحسابات مرتبة حسب الدور */
    public List<UserAccount> findAll() throws SQLException {
        List<UserAccount> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT + "ORDER BY role, username");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** يضيف حساباً جديداً. */
    public void insert(String username, String password, Role role, String fullName, String department) throws SQLException {
        Connection conn = DbUtil.connection();
        DbUtil.insertReturningId(conn, "Users", "user_id",
                new String[]{"username", "password", "role", "full_name", "department"},
                new Object[]{username, password, role.getDbValue(), fullName, department});
    }

    /** @return {@code true} إذا كان الحساب مرتبطاً بسجل طالب */
    public boolean isStudentAccount(String username) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Students s JOIN Users u ON u.user_id = s.user_id WHERE u.username = ?",
                username) > 0;
    }

    /** يحذف حساباً باسم المستخدم. */
    public void delete(String username) throws SQLException {
        DbUtil.update(DbUtil.connection(), "DELETE FROM Users WHERE username = ?", username);
    }

    /** @return عدد الحسابات */
    public int count() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Users");
    }
}

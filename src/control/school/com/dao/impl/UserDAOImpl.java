package control.school.com.dao.impl;

import control.school.com.dao.DbUtil;
import control.school.com.dao.UserDAO;
import control.school.com.model.enums.Role;
import control.school.com.model.user.StudentProfile;
import control.school.com.model.user.UserAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link UserDAO} على SQL Server — جدول {@code Users(user_id, username, password, role, full_name, department)}.
 */
public class UserDAOImpl implements UserDAO {

    private static final String SELECT = "SELECT user_id, username, password, role, full_name, department FROM Users ";

    private UserAccount map(ResultSet rs) throws SQLException {
        return new UserAccount(rs.getInt("user_id"), rs.getString("username"), rs.getString("password"),
                Role.fromDb(rs.getString("role")), rs.getString("full_name"), rs.getString("department"));
    }


    /**
     * يجلب البيانات الأكاديمية لحساب طالب.
     *
     * @param userId رقم المستخدم
     * @return بيانات الطالب، أو {@code null} إذا لم يوجد سجل
     */
    @Override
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
    @Override
    public List<UserAccount> findAll() throws SQLException {
        List<UserAccount> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT + "ORDER BY role, username");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** يضيف حساباً جديداً. */
    @Override
    public void insert(String username, String password, Role role, String fullName, String department) throws SQLException {
        Connection conn = DbUtil.connection();
        DbUtil.insertReturningId(conn, "Users", "user_id",
                new String[]{"username", "password", "role", "full_name", "department"},
                new Object[]{username, password, role.getDbValue(), fullName, department});
    }

    /** @return {@code true} إذا كان الحساب مرتبطاً بسجل طالب */
    @Override
    public boolean isStudentAccount(String username) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Students s JOIN Users u ON u.user_id = s.user_id WHERE u.username = ?",
                username) > 0;
    }

    /** يحذف حساباً باسم المستخدم. */
    @Override
    public void delete(String username) throws SQLException {
        DbUtil.update(DbUtil.connection(), "DELETE FROM Users WHERE username = ?", username);
    }

    /** @return عدد الحسابات */
    @Override
    public int count() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Users");
    }

    @Override
    public List<UserAccount> findByRole(Role role) throws SQLException {
        List<UserAccount> list = new ArrayList<>();
        for (UserAccount u : findAll()) {
            if (u.role() == role) list.add(u);
        }
        return list;
    }

    @Override
    public List<UserAccount> findLoginList() throws SQLException {
        List<UserAccount> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT user_id, username, role, full_name, department FROM Users ORDER BY role, username");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // كلمة المرور لا تُقرأ هنا: القائمة تُعرض في شاشة الدخول
                list.add(new UserAccount(rs.getInt("user_id"), rs.getString("username"), null,
                        Role.fromDb(rs.getString("role")), rs.getString("full_name"), rs.getString("department")));
            }
        }
        return list;
    }

    @Override
    public UserAccount findByUsername(String username) throws SQLException {
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT + "WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public boolean exists(String username) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Users WHERE username = ?", username) > 0;
    }


    @Override
    public void resetPassword(String username, String newPassword) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE Users SET password = ? WHERE username = ?", newPassword, username);
    }

    @Override
    public void updateDepartment(String username, String department) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE Users SET department = ? WHERE username = ?", department, username);
    }
}

package control.school.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// الوصول لجدول Users(user_id, username, password, role, full_name, department) + تسجيل الدخول
public class UserDAO {

    // توحيد قيم الصلاحية مهما كانت مكتوبة في قاعدة البيانات (admin / Administrator / ...)
    public static String normalizeRole(String role) {
        String r = role == null ? "" : role.trim().toLowerCase();
        if (r.contains("admin") || r.contains("مدير")) return "Administrator";
        if (r.contains("teach") || r.contains("معلم")) return "Teacher";
        if (r.contains("guard") || r.contains("parent") || r.contains("ولي")) return "Guardian";
        if (r.contains("stud") || r.contains("طالب")) return "Student";
        return role;
    }

    /**
     * يتحقق من اسم المستخدم وكلمة المرور ويرجع كائن من النوع المناسب
     * (Administrator / Teacher / Guardian / Student) — مثال على Polymorphism.
     */
    public User login(String username, String password) throws AuthenticationException, SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthenticationException("الرجاء إدخال اسم المستخدم وكلمة المرور");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            int userId;
            String role, fullName, dept;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT user_id, role, full_name, department FROM Users WHERE username = ? AND password = ?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new AuthenticationException("اسم المستخدم أو كلمة المرور غير صحيحة");
                    }
                    userId = rs.getInt("user_id");
                    role = normalizeRole(rs.getString("role"));
                    fullName = rs.getString("full_name");
                    dept = rs.getString("department");
                }
            }
            switch (role) {
                case "Administrator":
                    return new Administrator(username, password, 1);
                case "Teacher":
                    return new Teacher(username, password, dept == null ? "" : dept);
                case "Guardian":
                    return new Guardian(username, password, fullName == null ? username : fullName);
                case "Student":
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT student_code, full_name, class_name, major FROM Students WHERE user_id = ?")) {
                        ps.setInt(1, userId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new AuthenticationException("هذا الحساب غير مرتبط بسجل طالب");
                            }
                            Student s = new Student(username, password, rs.getString("student_code"),
                                    rs.getString("class_name"), rs.getString("major"));
                            s.setFullName(rs.getString("full_name"));
                            return s;
                        }
                    }
                default:
                    throw new AuthenticationException("صلاحية غير معروفة: " + role);
            }
        }
    }

    // كل صف: username, full_name, role(موحد), department
    public List<String[]> getAllUsers() throws SQLException {
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT username, full_name, role, department FROM Users ORDER BY role, username");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString(1), rs.getString(2), normalizeRole(rs.getString(3)), rs.getString(4)});
            }
        }
        return list;
    }

    public List<String> getUsernamesByRole(String role) throws SQLException {
        List<String> list = new ArrayList<>();
        for (String[] u : getAllUsers()) {
            if (role.equals(u[2])) list.add(u[0]);
        }
        return list;
    }

    public void addUser(String username, String password, String fullName, String role, String department)
            throws SQLException, ValidationException {
        if (username.isBlank() || password.isEmpty() || fullName.isBlank()) {
            throw new ValidationException("اسم المستخدم وكلمة المرور والاسم الكامل حقول إجبارية");
        }
        if (password.length() < 4) {
            throw new ValidationException("كلمة المرور يجب أن تكون 4 أحرف على الأقل");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            DbUtil.insertReturningId(conn, "Users", "user_id",
                    new String[]{"username", "password", "role", "full_name", "department"},
                    new Object[]{username.trim(), password, role, fullName.trim(), department});
        }
    }

    public void deleteUser(String username) throws SQLException, ValidationException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Students s JOIN Users u ON u.user_id = s.user_id WHERE u.username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new ValidationException("هذا حساب طالب، احذفه من صفحة الطلاب");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Users WHERE username = ?")) {
                ps.setString(1, username);
                ps.executeUpdate();
            }
        }
    }

    public int countUsers() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Users");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

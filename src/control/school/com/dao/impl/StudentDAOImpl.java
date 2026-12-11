package control.school.com.dao.impl;

import control.school.com.dao.DbUtil;
import control.school.com.dao.StudentDAO;
import control.school.com.model.user.Student;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * تنفيذ {@link StudentDAO} على SQL Server — جدول {@code Students} المرتبط بجدول {@code Users}:
 * <pre>
 * Students(student_id, user_id, student_code, full_name, class_name, major)
 * Users(user_id, username, password, role, full_name, department)
 * </pre>
 * رقم القيد في البرنامج ({@code studentId}) هو {@code student_code}.
 */
public class StudentDAOImpl implements StudentDAO {

    private static final String SELECT_BASE =
            "SELECT s.student_code, s.full_name, s.class_name, s.major, u.username, u.password "
                    + "FROM Students s LEFT JOIN Users u ON u.user_id = s.user_id ";

    private Student map(ResultSet rs) throws SQLException {
        String username = rs.getString("username");
        String password = rs.getString("password");
        Student s = new Student(username == null ? "" : username, password == null ? "" : password,
                rs.getString("student_code"), rs.getString("class_name"), rs.getString("major"));
        s.setFullName(rs.getString("full_name"));
        return s;
    }

    private List<Student> query(String where, Object... params) throws SQLException {
        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT_BASE + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** يبحث بالرقم أو الاسم أو اسم المستخدم أو الصف. */
    @Override
    public List<Student> search(String keyword) throws SQLException {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return query("WHERE s.student_code LIKE ? OR s.full_name LIKE ? OR u.username LIKE ? "
                + "OR s.class_name LIKE ? ORDER BY s.class_name, s.student_code", like, like, like, like);
    }

    /** @return طلاب صف معين */
    @Override
    public List<Student> findByClass(String className) throws SQLException {
        return query("WHERE s.class_name = ? ORDER BY s.student_code", className);
    }

    /** @return أبناء ولي أمر */
    @Override
    public List<Student> findChildrenOf(String guardianUsername) throws SQLException {
        return query("JOIN GuardianStudents g ON g.studentId = s.student_code WHERE g.guardianUsername = ?",
                guardianUsername);
    }

    /** @return أسماء الصفوف الموجودة */
    @Override
    public List<String> findClassNames() throws SQLException {
        List<String> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT DISTINCT class_name FROM Students WHERE class_name IS NOT NULL ORDER BY class_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    /** @return عدد الطلاب في كل صف */
    @Override
    public Map<String, Integer> countPerClass() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT ISNULL(class_name, N'غير محدد'), COUNT(*) FROM Students GROUP BY class_name ORDER BY class_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
        }
        return map;
    }

    /** إضافة طالب = حساب في Users + سجل في Students (في معاملة واحدة). */
    @Override
    public void insert(Student s) throws SQLException {
        DbUtil.inTransaction(conn -> {
            int userId = DbUtil.insertReturningId(conn, "Users", "user_id",
                    new String[]{"username", "password", "role", "full_name"},
                    new Object[]{s.getUsername(), s.getPassword(), "Student", s.getFullName()});
            DbUtil.insertReturningId(conn, "Students", "student_id",
                    new String[]{"user_id", "student_code", "full_name", "class_name", "major"},
                    new Object[]{userId, s.getStudentId(), s.getFullName(), s.getGradeLevel(), s.getMajor()});
            return null;
        });
    }

    /** يحدّث بيانات الطالب وحسابه، وينشئ له حساباً إذا لم يكن له. */
    @Override
    public void update(Student s) throws SQLException {
        DbUtil.inTransaction(conn -> {
            DbUtil.update(conn, "UPDATE Students SET full_name = ?, class_name = ?, major = ? WHERE student_code = ?",
                    s.getFullName(), s.getGradeLevel(), s.getMajor(), s.getStudentId());
            Integer userId = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM Students WHERE student_code = ?")) {
                ps.setString(1, s.getStudentId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) userId = (Integer) rs.getObject(1);
                }
            }
            if (userId != null) {
                DbUtil.update(conn, "UPDATE Users SET username = ?, password = ?, full_name = ? WHERE user_id = ?",
                        s.getUsername(), s.getPassword(), s.getFullName(), userId);
            } else {
                int newUser = DbUtil.insertReturningId(conn, "Users", "user_id",
                        new String[]{"username", "password", "role", "full_name"},
                        new Object[]{s.getUsername(), s.getPassword(), "Student", s.getFullName()});
                DbUtil.update(conn, "UPDATE Students SET user_id = ? WHERE student_code = ?", newUser, s.getStudentId());
            }
            return null;
        });
    }

    /** يحذف الطالب وكل بياناته المرتبطة وحسابه. */
    @Override
    public void delete(String studentCode) throws SQLException {
        DbUtil.inTransaction(conn -> {
            Integer studentPk = null, userId = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT student_id, user_id FROM Students WHERE student_code = ?")) {
                ps.setString(1, studentCode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        studentPk = rs.getInt(1);
                        userId = (Integer) rs.getObject(2);
                    }
                }
            }
            for (String table : new String[]{"GuardianStudents", "Attendance", "GradeAppeals"}) {
                DbUtil.update(conn, "DELETE FROM " + table + " WHERE studentId = ?", studentCode);
            }
            if (studentPk != null) {
                DbUtil.update(conn, "DELETE FROM Grades WHERE student_id = ?", studentPk);
                DbUtil.update(conn, "DELETE FROM Students WHERE student_id = ?", studentPk);
            }
            if (userId != null) {
                DbUtil.update(conn, "DELETE FROM Users WHERE user_id = ?", userId);
            }
            return null;
        });
    }

    /** @return عدد الطلاب */
    @Override
    public int count() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Students");
    }

    /** يربط الطالب بولي أمر (أو يلغي الربط إذا كان الاسم فارغاً). */
    @Override
    public void linkGuardian(String studentCode, String guardianUsername) throws SQLException {
        DbUtil.inTransaction(conn -> {
            DbUtil.update(conn, "DELETE FROM GuardianStudents WHERE studentId = ?", studentCode);
            if (guardianUsername != null && !guardianUsername.isBlank()) {
                DbUtil.update(conn, "INSERT INTO GuardianStudents (guardianUsername, studentId) VALUES (?, ?)",
                        guardianUsername, studentCode);
            }
            return null;
        });
    }

    /** @return اسم مستخدم ولي الأمر المرتبط، أو نص فارغ */
    @Override
    public String findGuardianOf(String studentCode) throws SQLException {
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT guardianUsername FROM GuardianStudents WHERE studentId = ?")) {
            ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "";
            }
        }
    }

    @Override
    public Map<String, String> findGuardianLinks() throws SQLException {
        Map<String, String> map = new LinkedHashMap<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT studentId, guardianUsername FROM GuardianStudents");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(1), rs.getString(2));
        }
        return map;
    }
}

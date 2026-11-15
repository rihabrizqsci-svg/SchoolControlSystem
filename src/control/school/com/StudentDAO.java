package control.school.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * الوصول لجدول Students المرتبط بجدول Users:
 * Students(student_id, user_id, student_code, full_name, class_name, major)
 * Users(user_id, username, password, role, full_name, department)
 * رقم القيد في البرنامج (studentId) = student_code
 */
public class StudentDAO {

    private static final String SELECT_BASE =
            "SELECT s.student_code, s.full_name, s.class_name, s.major, u.username, u.password "
                    + "FROM Students s LEFT JOIN Users u ON u.user_id = s.user_id ";

    public boolean addStudent(Student student) {
        try {
            insertStudent(student);
            System.out.println("A new student was inserted successfully!");
            return true;
        } catch (SQLException e) {
            System.out.println("Error while inserting student: " + e.getMessage());
            return false;
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        String username = rs.getString("username");
        String password = rs.getString("password");
        Student s = new Student(username == null ? "" : username, password == null ? "" : password,
                rs.getString("student_code"), rs.getString("class_name"), rs.getString("major"));
        s.setFullName(rs.getString("full_name"));
        return s;
    }

    // جلب الطلاب مع البحث (رقم القيد أو الاسم أو اسم المستخدم أو الصف)
    public List<Student> searchStudents(String keyword) throws SQLException {
        String query = SELECT_BASE + "WHERE s.student_code LIKE ? OR s.full_name LIKE ? OR u.username LIKE ? "
                + "OR s.class_name LIKE ? ORDER BY s.student_code";
        List<Student> list = new ArrayList<>();
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Student> getStudentsByGradeLevel(String gradeLevel) throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "WHERE s.class_name = ? ORDER BY s.student_code")) {
            ps.setString(1, gradeLevel);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<String> getGradeLevels() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DISTINCT class_name FROM Students WHERE class_name IS NOT NULL ORDER BY class_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    // إضافة طالب = حساب في Users + سجل في Students (في Transaction واحدة)
    public void insertStudent(Student s) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = DbUtil.insertReturningId(conn, "Users", "user_id",
                        new String[]{"username", "password", "role", "full_name"},
                        new Object[]{s.getUsername(), s.getPassword(), "Student", s.getFullName()});
                DbUtil.insertReturningId(conn, "Students", "student_id",
                        new String[]{"user_id", "student_code", "full_name", "class_name", "major"},
                        new Object[]{userId, s.getStudentId(), s.getFullName(), s.getGradeLevel(), s.getMajor()});
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void updateStudent(Student s) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Students SET full_name = ?, class_name = ?, major = ? WHERE student_code = ?")) {
                    ps.setString(1, s.getFullName());
                    ps.setString(2, s.getGradeLevel());
                    ps.setString(3, s.getMajor());
                    ps.setString(4, s.getStudentId());
                    ps.executeUpdate();
                }
                Integer userId = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM Students WHERE student_code = ?")) {
                    ps.setString(1, s.getStudentId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) userId = (Integer) rs.getObject(1);
                    }
                }
                if (userId != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE Users SET username = ?, password = ?, full_name = ? WHERE user_id = ?")) {
                        ps.setString(1, s.getUsername());
                        ps.setString(2, s.getPassword());
                        ps.setString(3, s.getFullName());
                        ps.setInt(4, userId);
                        ps.executeUpdate();
                    }
                } else {
                    // طالب قديم بلا حساب: ننشئ له حساباً ونربطه
                    int newUser = DbUtil.insertReturningId(conn, "Users", "user_id",
                            new String[]{"username", "password", "role", "full_name"},
                            new Object[]{s.getUsername(), s.getPassword(), "Student", s.getFullName()});
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE Students SET user_id = ? WHERE student_code = ?")) {
                        ps.setInt(1, newUser);
                        ps.setString(2, s.getStudentId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void deleteStudent(String studentCode) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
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
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + table + " WHERE studentId = ?")) {
                        ps.setString(1, studentCode);
                        ps.executeUpdate();
                    }
                }
                if (studentPk != null) {
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Grades WHERE student_id = ?")) {
                        ps.setInt(1, studentPk);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Students WHERE student_id = ?")) {
                        ps.setInt(1, studentPk);
                        ps.executeUpdate();
                    }
                }
                if (userId != null) {
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Users WHERE user_id = ?")) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public int countStudents() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Students");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ===== ربط الطالب بولي الأمر =====

    public void linkGuardian(String studentCode, String guardianUsername) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement del = conn.prepareStatement("DELETE FROM GuardianStudents WHERE studentId = ?")) {
                del.setString(1, studentCode);
                del.executeUpdate();
            }
            if (guardianUsername != null && !guardianUsername.isBlank()) {
                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO GuardianStudents (guardianUsername, studentId) VALUES (?, ?)")) {
                    ins.setString(1, guardianUsername);
                    ins.setString(2, studentCode);
                    ins.executeUpdate();
                }
            }
        }
    }

    public String getGuardianOf(String studentCode) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT guardianUsername FROM GuardianStudents WHERE studentId = ?")) {
            ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "";
            }
        }
    }

    public List<Student> getChildrenOf(String guardianUsername) throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE
                     + "JOIN GuardianStudents g ON g.studentId = s.student_code WHERE g.guardianUsername = ?")) {
            ps.setString(1, guardianUsername);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }
}

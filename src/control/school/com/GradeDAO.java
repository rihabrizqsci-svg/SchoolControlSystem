package control.school.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * الوصول لجداول المواد والدرجات:
 * Subjects(subject_id, subject_name, department)
 * Grades(grade_id, student_id, subject_id, assessment_name, score, teacher, approved)
 */
public class GradeDAO {

    private static final String SELECT_GRADES =
            "SELECT g.grade_id, s.student_code, sub.subject_name, g.assessment_name, g.score, g.teacher, g.approved "
                    + "FROM Grades g JOIN Students s ON s.student_id = g.student_id "
                    + "JOIN Subjects sub ON sub.subject_id = g.subject_id ";

    public List<String> getSubjects() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT subject_name FROM Subjects ORDER BY subject_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    // درجات طلاب مادة ومكون معين: student_code -> score
    public Map<String, Double> getMarks(String subject, AssessmentComponent component) throws SQLException {
        Map<String, Double> map = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_GRADES + "WHERE sub.subject_name = ?")) {
            ps.setString(1, subject);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (AssessmentComponent.fromDb(rs.getString("assessment_name")) == component) {
                        map.put(rs.getString("student_code"), rs.getDouble("score"));
                    }
                }
            }
        }
        return map;
    }

    private Integer findId(Connection conn, String sql, String value) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    // حفظ مجموعة درجات في Transaction واحدة (إدخال أو تحديث)
    public void saveGrades(List<GradeRecord> grades) throws SQLException, ValidationException {
        for (GradeRecord g : grades) {
            g.validate(); // استخدام الواجهة Validatable
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE Grades SET score = ?, teacher = ?, approved = 0 "
                            + "WHERE student_id = ? AND subject_id = ? AND assessment_name = ?")) {
                for (GradeRecord g : grades) {
                    Integer subjectId = findId(conn, "SELECT subject_id FROM Subjects WHERE subject_name = ?", g.subject());
                    Integer studentPk = findId(conn, "SELECT student_id FROM Students WHERE student_code = ?", g.studentId());
                    if (subjectId == null || studentPk == null) {
                        throw new ValidationException("المادة أو الطالب " + g.studentId() + " غير موجود في قاعدة البيانات");
                    }
                    upd.setDouble(1, g.mark());
                    upd.setString(2, g.teacher());
                    upd.setInt(3, studentPk);
                    upd.setInt(4, subjectId);
                    upd.setString(5, g.component().name());
                    if (upd.executeUpdate() == 0) {
                        DbUtil.insertReturningId(conn, "Grades", "grade_id",
                                new String[]{"student_id", "subject_id", "assessment_name", "score", "teacher", "approved"},
                                new Object[]{studentPk, subjectId, g.component().name(), g.mark(), g.teacher(), false});
                    }
                }
                conn.commit();
            } catch (SQLException | ValidationException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private List<GradeRecord> query(String where, String param) throws SQLException {
        List<GradeRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_GRADES + where)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AssessmentComponent comp = AssessmentComponent.fromDb(rs.getString("assessment_name"));
                    if (comp == null) continue; // مكون غير معروف من بيانات قديمة
                    list.add(new GradeRecord(rs.getInt("grade_id"), rs.getString("student_code"),
                            rs.getString("subject_name"), comp, rs.getDouble("score"),
                            rs.getString("teacher"), rs.getBoolean("approved")));
                }
            }
        }
        return list;
    }

    // الدرجات غير المعتمدة (subject = null تعني كل المواد)
    public List<GradeRecord> getPendingGrades(String subject) throws SQLException {
        if (subject == null) {
            return query("WHERE g.approved = 0 ORDER BY sub.subject_name, s.student_code", null);
        }
        return query("WHERE g.approved = 0 AND sub.subject_name = ? ORDER BY s.student_code", subject);
    }

    // الدرجات المعتمدة فقط للطالب (هي التي تظهر في النتيجة)
    public List<GradeRecord> getApprovedGrades(String studentCode) throws SQLException {
        return query("WHERE g.approved = 1 AND s.student_code = ? ORDER BY sub.subject_name", studentCode);
    }

    public void approve(List<Integer> ids) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE Grades SET approved = 1 WHERE grade_id = ?")) {
            for (int id : ids) {
                ps.setInt(1, id);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public int countPending() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Grades WHERE approved = 0");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

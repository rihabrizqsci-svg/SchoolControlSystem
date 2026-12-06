package control.school.com.dataaccess;

import control.school.com.domain.AssessmentComponent;
import control.school.com.domain.GradeRecord;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * الوصول لجداول المواد والدرجات:
 * <pre>
 * Subjects(subject_id, subject_name, department)
 * Grades(grade_id, student_id, subject_id, assessment_name, score, teacher, approved)
 * </pre>
 */
public class GradeDAO {

    private static final String SELECT_GRADES =
            "SELECT g.grade_id, s.student_code, sub.subject_name, g.assessment_name, g.score, g.teacher, g.approved "
                    + "FROM Grades g JOIN Students s ON s.student_id = g.student_id "
                    + "JOIN Subjects sub ON sub.subject_id = g.subject_id ";

    /** @return أسماء المواد */
    public List<String> findSubjectNames() throws SQLException {
        List<String> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement("SELECT subject_name FROM Subjects ORDER BY subject_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    /** @return رقم المادة، أو {@code null} إذا لم توجد */
    public Integer findSubjectId(String subjectName) throws SQLException {
        int id = DbUtil.scalarInt("SELECT ISNULL(MAX(subject_id), -1) FROM Subjects WHERE subject_name = ?", subjectName);
        return id < 0 ? null : id;
    }

    /** @return المفتاح الداخلي للطالب، أو {@code null} إذا لم يوجد */
    public Integer findStudentPk(String studentCode) throws SQLException {
        int id = DbUtil.scalarInt("SELECT ISNULL(MAX(student_id), -1) FROM Students WHERE student_code = ?", studentCode);
        return id < 0 ? null : id;
    }

    private List<GradeRecord> query(String where, Object... params) throws SQLException {
        List<GradeRecord> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT_GRADES + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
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

    /** @return كل درجات مادة معينة */
    public List<GradeRecord> findBySubject(String subject) throws SQLException {
        return query("WHERE sub.subject_name = ?", subject);
    }

    /** @return الدرجات غير المعتمدة ({@code subject = null} تعني كل المواد) */
    public List<GradeRecord> findPending(String subject) throws SQLException {
        if (subject == null) {
            return query("WHERE g.approved = 0 ORDER BY sub.subject_name, s.student_code");
        }
        return query("WHERE g.approved = 0 AND sub.subject_name = ? ORDER BY s.student_code", subject);
    }

    /** @return الدرجات المعتمدة لطالب */
    public List<GradeRecord> findApprovedByStudent(String studentCode) throws SQLException {
        return query("WHERE g.approved = 1 AND s.student_code = ? ORDER BY sub.subject_name", studentCode);
    }

    /** @return كل الدرجات المعتمدة (للتقارير والإحصائيات) */
    public List<GradeRecord> findAllApproved() throws SQLException {
        return query("WHERE g.approved = 1 ORDER BY s.student_code, sub.subject_name");
    }

    /**
     * يحفظ درجة: يحدّثها إذا كانت موجودة وإلا يضيفها، ويعيدها لحالة "غير معتمدة".
     */
    public void upsert(java.sql.Connection conn, int studentPk, int subjectId, GradeRecord g) throws SQLException {
        int updated = DbUtil.update(conn,
                "UPDATE Grades SET score = ?, teacher = ?, approved = 0 WHERE student_id = ? AND subject_id = ? AND assessment_name = ?",
                g.mark(), g.teacher(), studentPk, subjectId, g.component().name());
        if (updated == 0) {
            DbUtil.insertReturningId(conn, "Grades", "grade_id",
                    new String[]{"student_id", "subject_id", "assessment_name", "score", "teacher", "approved"},
                    new Object[]{studentPk, subjectId, g.component().name(), g.mark(), g.teacher(), false});
        }
    }

    /** يعتمد مجموعة درجات. */
    public void approve(List<Integer> ids) throws SQLException {
        try (PreparedStatement ps = DbUtil.connection().prepareStatement("UPDATE Grades SET approved = 1 WHERE grade_id = ?")) {
            for (int id : ids) {
                ps.setInt(1, id);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** @return عدد الدرجات غير المعتمدة */
    public int countPending() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Grades WHERE approved = 0");
    }

    /** @return عدد المواد */
    public int countSubjects() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Subjects");
    }
}

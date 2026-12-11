package control.school.com.dao.impl;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.DbUtil;
import control.school.com.dao.GradeDAO;
import control.school.com.dao.GradeSchemeDAO;
import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeRecord;
import control.school.com.model.academic.GradeScheme;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * تنفيذ {@link GradeDAO} على SQL Server — جدول الدرجات (والمواد للربط):
 * <pre>
 * Subjects(subject_id, subject_name, department)
 * Grades(grade_id, student_id, subject_id, assessment_name, score, teacher, approved, term_id)
 * </pre>
 */
public class GradeDAOImpl implements GradeDAO {

    private static final String SELECT_GRADES =
            "SELECT g.grade_id, g.term_id, s.student_code, sub.subject_name, g.assessment_name, g.score, g.teacher, g.approved "
                    + "FROM Grades g JOIN Students s ON s.student_id = g.student_id "
                    + "JOIN Subjects sub ON sub.subject_id = g.subject_id ";

    /** @return المفتاح الداخلي للطالب، أو {@code null} إذا لم يوجد */
    @Override
    public Integer findStudentPk(String studentCode) throws SQLException {
        int id = DbUtil.scalarInt("SELECT ISNULL(MAX(student_id), -1) FROM Students WHERE student_code = ?", studentCode);
        return id < 0 ? null : id;
    }

    // سطر خام من جدول الدرجات قبل ربطه بمكون الدرجة
    private record Row(int id, Integer termId, String student, String subject, String component,
                       double score, String teacher, boolean approved) {
    }

    private List<GradeRecord> query(String where, Object... params) throws SQLException {
        // 1) قراءة السطور (ثم إغلاق ResultSet قبل أي استعلام آخر)
        List<Row> rows = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(SELECT_GRADES + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int termId = rs.getInt("term_id");
                    Integer term = rs.wasNull() ? null : termId;
                    rows.add(new Row(rs.getInt("grade_id"), term, rs.getString("student_code"),
                            rs.getString("subject_name"), rs.getString("assessment_name"), rs.getDouble("score"),
                            rs.getString("teacher"), rs.getBoolean("approved")));
                }
            }
        }
        // 2) ربط كل درجة بمكونها في توزيع درجات فصلها
        GradeSchemeDAO schemeDAO = DAOFactory.getGradeSchemeDAO();
        Map<Integer, GradeScheme> schemes = new HashMap<>(); // توزيع كل فصل يُقرأ مرة واحدة
        List<GradeRecord> list = new ArrayList<>();
        for (Row r : rows) {
            GradeScheme scheme = schemes.get(r.termId());
            if (scheme == null) {
                scheme = schemeDAO.loadScheme(r.termId());
                schemes.put(r.termId(), scheme);
            }
            GradeComponent comp = scheme.find(r.component());
            if (comp == null) continue; // مكون غير موجود في توزيع الفصل
            list.add(new GradeRecord(r.id(), r.student(), r.subject(), comp, r.score(), r.teacher(), r.approved()));
        }
        return list;
    }

    // شرط الفصل: termId = null يعني كل الفصول
    private static String term(Integer termId) {
        return termId == null ? "" : " AND g.term_id = " + termId.intValue();
    }

    @Override
    public List<GradeRecord> findBySubject(String subject, Integer termId) throws SQLException {
        return query("WHERE sub.subject_name = ?" + term(termId), subject);
    }

    @Override
    public List<GradeRecord> findPending(String subject, Integer termId) throws SQLException {
        if (subject == null) {
            return query("WHERE g.approved = 0" + term(termId) + " ORDER BY sub.subject_name, s.student_code");
        }
        return query("WHERE g.approved = 0 AND sub.subject_name = ?" + term(termId) + " ORDER BY s.student_code", subject);
    }

    @Override
    public List<GradeRecord> findApprovedByStudent(String studentCode, Integer termId) throws SQLException {
        return query("WHERE g.approved = 1 AND s.student_code = ?" + term(termId) + " ORDER BY sub.subject_name", studentCode);
    }

    @Override
    public List<GradeRecord> findAllApproved(Integer termId) throws SQLException {
        return query("WHERE g.approved = 1" + term(termId) + " ORDER BY s.student_code, sub.subject_name");
    }

    @Override
    public void upsert(Connection conn, int studentPk, int subjectId, int termId, GradeRecord g) throws SQLException {
        int updated = DbUtil.update(conn,
                "UPDATE Grades SET score = ?, teacher = ?, approved = 0 "
                        + "WHERE student_id = ? AND subject_id = ? AND assessment_name = ? AND term_id = ?",
                g.mark(), g.teacher(), studentPk, subjectId, g.component().getName(), termId);
        if (updated == 0) {
            DbUtil.insertReturningId(conn, "Grades", "grade_id",
                    new String[]{"student_id", "subject_id", "assessment_name", "score", "teacher", "approved", "term_id"},
                    new Object[]{studentPk, subjectId, g.component().getName(), g.mark(), g.teacher(), false, termId});
        }
    }

    @Override
    public void approve(List<Integer> ids) throws SQLException {
        try (PreparedStatement ps = DbUtil.connection().prepareStatement("UPDATE Grades SET approved = 1 WHERE grade_id = ?")) {
            for (int id : ids) {
                ps.setInt(1, id);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public int countPending(Integer termId) throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM Grades g WHERE g.approved = 0" + term(termId));
    }
}

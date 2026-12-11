package control.school.com.dao.impl;

import control.school.com.dao.AppealDAO;
import control.school.com.dao.DbUtil;
import control.school.com.model.academic.GradeAppeal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * تنفيذ {@link AppealDAO} على SQL Server — جدول {@code GradeAppeals}.
 */
public class AppealDAOImpl implements AppealDAO {

    /** يضيف تظلماً جديداً بحالة "قيد المراجعة". */
    @Override
    public void insert(GradeAppeal appeal) throws SQLException {
        DbUtil.update(DbUtil.connection(),
                "INSERT INTO GradeAppeals (studentId, subject, reason, status) VALUES (?, ?, ?, 'Pending')",
                appeal.getStudentId(), appeal.getSubject(), appeal.getReason().trim());
    }

    /** @return التظلمات ({@code studentCode = null} تعني كل التظلمات) */
    @Override
    public List<GradeAppeal> find(String studentCode) throws SQLException {
        String sql = "SELECT id, studentId, subject, reason, status, decision FROM GradeAppeals"
                + (studentCode == null ? "" : " WHERE studentId = ?") + " ORDER BY id DESC";
        List<GradeAppeal> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(sql)) {
            if (studentCode != null) ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradeAppeal(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getString(6)));
                }
            }
        }
        return list;
    }

    /** يسجل قرار الإدارة في التظلم. */
    @Override
    public void decide(int id, boolean accepted, String decision) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE GradeAppeals SET status = ?, decision = ? WHERE id = ?",
                accepted ? "Accepted" : "Rejected", decision, id);
    }

    /** @return عدد التظلمات قيد المراجعة */
    @Override
    public int countOpen() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM GradeAppeals WHERE status = 'Pending'");
    }
}

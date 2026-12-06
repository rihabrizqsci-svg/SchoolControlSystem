package control.school.com.dataaccess;

import control.school.com.domain.GradeAppeal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * الوصول لجدول {@code GradeAppeals}.
 */
public class AppealDAO {

    /** يضيف تظلماً جديداً بحالة "قيد المراجعة". */
    public void insert(GradeAppeal appeal) throws SQLException {
        DbUtil.update(DbUtil.connection(),
                "INSERT INTO GradeAppeals (studentId, subject, reason, status) VALUES (?, ?, ?, 'Pending')",
                appeal.getStudentId(), appeal.getSubject(), appeal.getReason().trim());
    }

    /** @return التظلمات ({@code studentCode = null} تعني كل التظلمات) */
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
    public void decide(int id, boolean accepted, String decision) throws SQLException {
        DbUtil.update(DbUtil.connection(), "UPDATE GradeAppeals SET status = ?, decision = ? WHERE id = ?",
                accepted ? "Accepted" : "Rejected", decision, id);
    }

    /** @return عدد التظلمات قيد المراجعة */
    public int countOpen() throws SQLException {
        return DbUtil.scalarInt("SELECT COUNT(*) FROM GradeAppeals WHERE status = 'Pending'");
    }
}

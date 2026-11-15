package control.school.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// الوصول لجدول التظلمات
public class AppealDAO {

    public void submit(GradeAppeal appeal) throws SQLException, ValidationException {
        appeal.validate();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO GradeAppeals (studentId, subject, reason, status) VALUES (?, ?, ?, 'Pending')")) {
            ps.setString(1, appeal.getStudentId());
            ps.setString(2, appeal.getSubject());
            ps.setString(3, appeal.getReason().trim());
            ps.executeUpdate();
        }
    }

    // studentId = null تعني كل التظلمات (للمدير)
    public List<GradeAppeal> getAppeals(String studentId) throws SQLException {
        String sql = "SELECT id, studentId, subject, reason, status, decision FROM GradeAppeals"
                + (studentId == null ? "" : " WHERE studentId = ?") + " ORDER BY id DESC";
        List<GradeAppeal> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (studentId != null) ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradeAppeal(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getString(6)));
                }
            }
        }
        return list;
    }

    public void decide(int id, boolean accepted, String decision) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE GradeAppeals SET status = ?, decision = ? WHERE id = ?")) {
            ps.setString(1, accepted ? "Accepted" : "Rejected");
            ps.setString(2, decision);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public int countOpen() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM GradeAppeals WHERE status = 'Pending'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

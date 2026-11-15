package control.school.com;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// الوصول لجدول الحضور
public class AttendanceDAO {

    // حضور يوم معين: studentId -> status
    public Map<String, AttendanceStatus> getAttendance(LocalDate date) throws SQLException {
        Map<String, AttendanceStatus> map = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT studentId, status FROM Attendance WHERE attDate = ?")) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), AttendanceStatus.valueOf(rs.getString(2)));
            }
        }
        return map;
    }

    public void saveAttendance(List<AttendanceRecord> records) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement del = conn.prepareStatement("DELETE FROM Attendance WHERE studentId = ? AND attDate = ?");
                 PreparedStatement ins = conn.prepareStatement(
                         "INSERT INTO Attendance (studentId, attDate, status, teacher) VALUES (?, ?, ?, ?)")) {
                for (AttendanceRecord r : records) {
                    del.setString(1, r.studentId());
                    del.setDate(2, Date.valueOf(r.date()));
                    del.executeUpdate();
                    ins.setString(1, r.studentId());
                    ins.setDate(2, Date.valueOf(r.date()));
                    ins.setString(3, r.status().name());
                    ins.setString(4, r.teacher());
                    ins.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<AttendanceRecord> getStudentAttendance(String studentId) throws SQLException {
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT attDate, status, teacher FROM Attendance WHERE studentId = ? ORDER BY attDate DESC")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AttendanceRecord(studentId, rs.getDate(1).toLocalDate(),
                            AttendanceStatus.valueOf(rs.getString(2)), rs.getString(3)));
                }
            }
        }
        return list;
    }
}

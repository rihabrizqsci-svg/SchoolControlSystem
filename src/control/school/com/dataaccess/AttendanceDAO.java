package control.school.com.dataaccess;

import control.school.com.domain.AttendanceRecord;
import control.school.com.domain.AttendanceStatus;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * الوصول لجدول {@code Attendance(id, studentId, attDate, status, teacher)}.
 */
public class AttendanceDAO {

    /** @return حضور يوم معين: رقم القيد ← الحالة */
    public Map<String, AttendanceStatus> findByDate(LocalDate date) throws SQLException {
        Map<String, AttendanceStatus> map = new HashMap<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement("SELECT studentId, status FROM Attendance WHERE attDate = ?")) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), AttendanceStatus.valueOf(rs.getString(2)));
            }
        }
        return map;
    }

    /** يحفظ حضور مجموعة طلاب (يستبدل أي تسجيل سابق لنفس اليوم) في معاملة واحدة. */
    public void saveAll(List<AttendanceRecord> records) throws SQLException {
        DbUtil.inTransaction(conn -> {
            for (AttendanceRecord r : records) {
                DbUtil.update(conn, "DELETE FROM Attendance WHERE studentId = ? AND attDate = ?",
                        r.studentId(), Date.valueOf(r.date()));
                DbUtil.update(conn, "INSERT INTO Attendance (studentId, attDate, status, teacher) VALUES (?, ?, ?, ?)",
                        r.studentId(), Date.valueOf(r.date()), r.status().name(), r.teacher());
            }
            return null;
        });
    }

    private List<AttendanceRecord> query(String where, Object... params) throws SQLException {
        List<AttendanceRecord> list = new ArrayList<>();
        try (PreparedStatement ps = DbUtil.connection().prepareStatement(
                "SELECT studentId, attDate, status, teacher FROM Attendance " + where)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AttendanceRecord(rs.getString(1), rs.getDate(2).toLocalDate(),
                            AttendanceStatus.valueOf(rs.getString(3)), rs.getString(4)));
                }
            }
        }
        return list;
    }

    /** @return سجل حضور طالب (الأحدث أولاً) */
    public List<AttendanceRecord> findByStudent(String studentCode) throws SQLException {
        return query("WHERE studentId = ? ORDER BY attDate DESC", studentCode);
    }

    /** @return كل سجلات الحضور (للتقارير والإحصائيات) */
    public List<AttendanceRecord> findAll() throws SQLException {
        return query("ORDER BY studentId, attDate");
    }
}
